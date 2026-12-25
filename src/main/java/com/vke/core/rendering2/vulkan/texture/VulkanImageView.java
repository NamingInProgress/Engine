package com.vke.core.rendering2.vulkan.texture;

import com.vke.api.rendering2.renderer.textures.ImageView;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;

public class VulkanImageView implements ImageView {

    public VulkanImageView(VulkanRenderSystem sys, Description desc) {

    }

    @Override
    public Description description() {
        return null;
    }

    @Override
    public void free() {

    }
}
