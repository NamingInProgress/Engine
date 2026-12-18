package com.vke.core.rendering2.vulkan.window;

import com.vke.api.rendering2.window.Surface;
import com.vke.api.window2.Window;
import com.vke.core.rendering2.vulkan.device.VulkanQueue;

public record VulkanSurface(Window window, long surface, VulkanQueue presentQueue) implements Surface { }
