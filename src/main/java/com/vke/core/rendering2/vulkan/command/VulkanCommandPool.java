package com.vke.core.rendering2.vulkan.command;

import com.vke.api.rendering2.renderer.QueueType;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import com.vke.utils.io.Disposable;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK14;
import org.lwjgl.vulkan.VkCommandPoolCreateInfo;

import java.nio.LongBuffer;

public class VulkanCommandPool implements Disposable {
    private static final String HERE = "CommandPool";

    private final VulkanRenderDevice device;
    private final long handle;

    public VulkanCommandPool(VulkanRenderSystem sys, QueueType qt) {
        this.device = sys.device();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandPoolCreateInfo ci = VkCommandPoolCreateInfo.calloc(stack)
                    .sType$Default()
                    .flags(VK14.VK_COMMAND_POOL_CREATE_RESET_COMMAND_BUFFER_BIT)
                    .queueFamilyIndex(device.getQueue(qt).getFamilyIndex());

            LongBuffer pPool = stack.mallocLong(1);
            device.checkVk(
                    VK14.vkCreateCommandPool(device.getVkDevice(), ci, null, pPool),
                    new IllegalStateException("Failed to create Command Pool for queue type: " + qt),
                    HERE
            );
            this.handle = pPool.get(0);
        }
    }

    public void reset() {
        VK14.vkResetCommandPool(device.getVkDevice(), handle, 0);
    }

    public long getHandle() {
        return handle;
    }

    @Override
    public void free() {
        VK14.vkDestroyCommandPool(device.getVkDevice(), handle, null);
    }
}
