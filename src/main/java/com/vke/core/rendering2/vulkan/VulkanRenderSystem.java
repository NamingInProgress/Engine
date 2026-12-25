package com.vke.core.rendering2.vulkan;

import com.vke.api.rendering2.RenderSystem;
import com.vke.core.Context;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;

public class VulkanRenderSystem extends RenderSystem {
    private final VulkanRenderer renderer;

    public VulkanRenderSystem(Context baseContext, VulkanRenderer renderer) {
        super(baseContext);
        this.renderer = renderer;
    }

    @Override
    public VulkanRenderer renderer() {
        return renderer;
    }

    @Override
    public VulkanRenderDevice device() {
        return renderer.device;
    }

    @Override
    public FrameCounter frameCounter() { return renderer.frameCounter; }
}
