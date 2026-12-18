package com.vke.core.rendering2.vulkan.buffer;

import com.vke.api.rendering2.renderer.buffer.GpuBuffer;
import com.vke.api.rendering2.renderer.buffer.GpuBufferView;
import com.vke.core.VkeProperties;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.VulkanUtils;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.util.vma.VmaAllocationCreateInfo;
import org.lwjgl.util.vma.VmaAllocationInfo;
import org.lwjgl.vulkan.VK14;
import org.lwjgl.vulkan.VkBufferCreateInfo;

import java.nio.ByteBuffer;
import java.nio.LongBuffer;

public class VulkanGpuBuffer implements GpuBuffer {
    private static final String HERE = "VulkanGpuBuffer";

    private static int counter;

    private final VulkanRenderSystem sys;
    private final VulkanRenderDevice device;
    private final long size;

    private final long buffer, allocation;
    private final VmaAllocationInfo allocationInfo;

    private final boolean hostVisible;
    private final boolean defaultMap;

    private int id;

    public VulkanGpuBuffer(VulkanRenderSystem sys, GpuBuffer.Description desc) {
        this.sys = sys;
        this.device = sys.device();
        this.size = desc.size();
        this.defaultMap = desc.map();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkBufferCreateInfo ci = VkBufferCreateInfo.calloc(stack)
                    .sType$Default()
                    .size(size)
                    .usage(VulkanUtils.getBufferUsageFlags(desc.bufferUsage()));

            int flags = VulkanUtils.vmaFlagsFromMemoryUsage(desc.memoryUsage());

            if (desc.map()) {
                flags |= Vma.VMA_ALLOCATION_CREATE_MAPPED_BIT;
            }

            VmaAllocationCreateInfo allocCI = VmaAllocationCreateInfo.calloc(stack)
                    .usage(VulkanUtils.getMemoryUsageFlags(desc.memoryUsage()))
                    .flags(flags);

            hostVisible = flags == 0;

            LongBuffer pBuffer = stack.mallocLong(1);
            PointerBuffer pAllocation = stack.mallocPointer(1);
            VmaAllocationInfo ai = VmaAllocationInfo.calloc();

            device.checkVk(
                    Vma.vmaCreateBuffer(device.getVmaAllocator(), ci, allocCI, pBuffer, pAllocation, ai),
                    new IllegalStateException("Unabled to create GPU buffer"),
                    HERE
            );

            this.buffer = pBuffer.get(0);
            this.allocation = pAllocation.get(0);
            this.allocationInfo = ai;

            if (VkeProperties.vulkanNameObjects(sys)) {
                id = counter;
                VulkanUtils.debugName(sys, "Gpu Buffer #" + counter++, buffer, VK14.VK_OBJECT_TYPE_BUFFER);
            }
        }
    }

    @Override
    public long size() {
        return size;
    }

    @Override
    public void upload(long offset, ByteBuffer data) {
        if (offset + data.remaining() > size) {
            sys.throwException(new OutOfMemoryError("ByteBuffer is too large for this GPU buffer"), HERE);
        }

        if (isHostVisible()) {
            Vma.vmaCopyMemoryToAllocation(device.getVmaAllocator(), data, allocation, offset);
        } else {
            sys.throwException(new UnsupportedOperationException("Uploading to non host visible GPU buffers is not yet implemented"), HERE);
        }
    }

    @Override
    public boolean isHostVisible() {
        return hostVisible;
    }

    @Override
    public GpuBufferView map(long offset, long size) {
        if (allocationInfo.pMappedData() == MemoryUtil.NULL) {
            try (MemoryStack stack = MemoryStack.stackPush()) {
                PointerBuffer pMappedMemory = stack.mallocPointer(1);
                device.checkVk(
                        Vma.vmaMapMemory(device.getVmaAllocator(), allocation, pMappedMemory),
                        new IllegalStateException("Failed to map GPU memory"),
                        HERE
                );
            }
        }

        return new VulkanGpuBufferView(this, allocationInfo.pMappedData(), size);
    }

    @Override
    public void unmap() {
        if (defaultMap) return;
        if (allocationInfo.pMappedData() != MemoryUtil.NULL) {
            Vma.vmaUnmapMemory(device.getVmaAllocator(), allocation);
        }
    }

    @Override
    public void free() {
        unmap();
        Vma.vmaDestroyBuffer(device.getVmaAllocator(), buffer, allocation);
        allocationInfo.free();
    }
}
