package com.vke.core.rendering2.vulkan.window;

import com.vke.api.rendering2.window.Surface;
import com.vke.api.window2.Window;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.device.VulkanQueue;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import org.lwjgl.vulkan.KHRSurface;

import java.util.Objects;

public final class VulkanSurface implements Surface {
    private final VulkanRenderDevice device;
    private final Window window;
    private final long surface;
    private final VulkanQueue presentQueue;

    public VulkanSurface(VulkanRenderSystem sys, Window window, long surface, VulkanQueue presentQueue) {
        this.device = sys.device();
        this.window = window;
        this.surface = surface;
        this.presentQueue = presentQueue;
    }

    @Override
    public void free() {
        KHRSurface.vkDestroySurfaceKHR(device.getInstance(), surface, null);
    }

    public Window window() {
        return window;
    }

    public long surface() {
        return surface;
    }

    public VulkanQueue presentQueue() {
        return presentQueue;
    }
}
