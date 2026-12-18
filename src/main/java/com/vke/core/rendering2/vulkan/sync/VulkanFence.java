package com.vke.core.rendering2.vulkan.sync;

import com.vke.api.rendering2.renderer.sync.Fence;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK14;
import org.lwjgl.vulkan.VkFenceCreateInfo;

import java.nio.LongBuffer;

public class VulkanFence implements Fence {

    private static final String HERE = "VulkanFence";

    private final VulkanRenderDevice device;
    private final long handle;

    public VulkanFence(VulkanRenderSystem sys) {
        this(sys, true);
    }

    public VulkanFence(VulkanRenderSystem sys, boolean createSignaled) {
        this.device = sys.device();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkFenceCreateInfo ci = VkFenceCreateInfo.calloc(stack)
                    .sType$Default();

            if (createSignaled) {
                ci.flags(VK14.VK_FENCE_CREATE_SIGNALED_BIT);
            }

            LongBuffer pFence = stack.mallocLong(1);
            device.checkVk(
                    VK14.vkCreateFence(device.getVkDevice(), ci, null, pFence),
                    new IllegalStateException("Failed to create VulkanFence"),
                    HERE
            );
            this.handle = pFence.get(0);
        }
    }

    public long getHandle() {
        return handle;
    }

    @Override
    public boolean isSignaled() {
        return VK14.vkGetFenceStatus(device.getVkDevice(), handle) == VK14.VK_SUCCESS;
    }

    @Override
    public int waitForFence() {
        return waitForFence(-1L);
    }

    @Override
    public void reset() {
        VK14.vkResetFences(device.getVkDevice(), handle);
    }

    @Override
    public int waitForFence(long timeout) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            return device.checkVk(
                    VK14.vkWaitForFences(device.getVkDevice(), stack.longs(handle), true, timeout),
                    new IllegalStateException("Could not wait for fence"),
                    HERE
            );
        }
    }

    @Override
    public void free() {
        VK14.vkDestroyFence(device.getVkDevice(), handle, null);
    }
}
