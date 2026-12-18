package com.vke.core.rendering2.vulkan.window;

import com.vke.api.rendering2.renderer.Renderer;
import com.vke.api.rendering2.window.WindowRendererBridge;
import com.vke.api.window2.Window;
import com.vke.core.rendering2.vulkan.VulkanRenderer;
import com.vke.core.rendering2.vulkan.device.VulkanQueue;
import com.vke.core.window2.GlfwWindow;
import org.lwjgl.glfw.GLFWVulkan;
import org.lwjgl.system.MemoryStack;

import java.nio.LongBuffer;

public class GlfwVulkanIntegration implements WindowRendererBridge {
    @Override
    @SuppressWarnings("unchecked")
    public VulkanSurface getSurface(Renderer renderer, Window window) {
        GlfwWindow glfw = (GlfwWindow) window;
        VulkanRenderer vkr = (VulkanRenderer) renderer;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            LongBuffer pSurface = stack.mallocLong(1);
            GLFWVulkan.glfwCreateWindowSurface(vkr.getDevice().getInstance(), glfw.getHandle(), null, pSurface);
            VulkanQueue presentQueue = vkr.renderSystem().device().getLogicalDevice().choosePresentQueue(pSurface.get(0));

            if (presentQueue == null) {
                throw new RuntimeException("Handling this is not implemented yet");
            }

            return new VulkanSurface(window, pSurface.get(0), presentQueue);
        }
    }
}
