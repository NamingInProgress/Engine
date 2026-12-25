package com.vke.core.rendering2.vulkan.target;

import com.vke.api.rendering2.renderer.target.TextureRenderTarget;
import com.vke.core.rendering2.target.service.RenderTargetManager;
import com.vke.core.rendering2.vulkan.texture.VulkanTexture;

public class VulkanTextureTarget extends TextureRenderTarget {
    private final VulkanTexture texture;

    public VulkanTextureTarget(RenderTargetManager tm, VulkanTexture texture) {
        super(tm);
        this.texture = texture;
    }

    @Override
    public VulkanTexture renderTarget() {
        return texture;
    }

    @Override
    public void free() {
        texture.free();
    }
}
