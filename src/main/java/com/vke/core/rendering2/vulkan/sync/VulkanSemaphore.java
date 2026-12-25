package com.vke.core.rendering2.vulkan.sync;

import com.vke.api.rendering2.renderer.sync.Semaphore;
import com.vke.api.rendering2.renderer.sync.SemaphoreType;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK14;
import org.lwjgl.vulkan.VkSemaphoreCreateInfo;
import org.lwjgl.vulkan.VkSemaphoreTypeCreateInfo;

import java.nio.LongBuffer;

public class VulkanSemaphore implements Semaphore {

    private static final String HERE = "VulkanSemaphore";

    private final VulkanRenderDevice device;
    private final SemaphoreType semaphoreType;
    private final long handle;

    public VulkanSemaphore(VulkanRenderSystem sys) {
        this(sys, SemaphoreType.Binary);
    }

    public VulkanSemaphore(VulkanRenderSystem sys, SemaphoreType semaphoreType) {
        this.device = sys.device();
        this.semaphoreType = semaphoreType;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkSemaphoreCreateInfo ci = VkSemaphoreCreateInfo.calloc(stack)
                    .sType$Default();

            if (semaphoreType == SemaphoreType.Timeline) {
                VkSemaphoreTypeCreateInfo semaphoreTypeCI = VkSemaphoreTypeCreateInfo.calloc(stack)
                        .sType$Default()
                        .semaphoreType(VK14.VK_SEMAPHORE_TYPE_TIMELINE);

                ci.pNext(semaphoreTypeCI);
            }

            LongBuffer pSemaphore = stack.mallocLong(1);
            device.checkVk(
                    VK14.vkCreateSemaphore(device.getVkDevice(), ci, null, pSemaphore),
                    new IllegalStateException("Failed to create VulkanSemaphore"),
                    HERE
            );
            this.handle = pSemaphore.get(0);
        }
    }

    public long getHandle() {
        return handle;
    }

    @Override
    public SemaphoreType getType() {
        return semaphoreType;
    }

    @Override
    public void free() {
        VK14.vkDestroySemaphore(device.getVkDevice(), handle, null);
    }
}
