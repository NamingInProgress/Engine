package com.vke.core.rendering2.vulkan.target;

import com.vke.api.rendering2.renderer.target.RenderTarget;
import com.vke.api.rendering2.renderer.textures.Texture;
import com.vke.api.window2.Window;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;

public class VulkanWindowTarget implements RenderTarget {

    private final VulkanRenderSystem sys;

    private final Window window;

    public VulkanWindowTarget(VulkanRenderSystem sys, Window window) {
        this.sys = sys;
        this.window = window;


    }

    @Override
    public Texture renderTarget() {
        return null;
    }
}
