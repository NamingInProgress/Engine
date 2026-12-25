package com.vke.core.rendering2.vulkan.command;

import com.vke.api.rendering2.renderer.textures.ImageAspect;
import com.vke.api.rendering2.renderer.textures.ImageState;

import java.util.EnumSet;

// TODO: Possibly look into not creating an object
public record VulkanImageBarrier(long texture, VulkanMemoryBarrier barrier, ImageState oldState, ImageState newState,
                                 int baseMip, int mipCount, int baseLayer, int arrayLayers, EnumSet<ImageAspect> aspect) {

    public VulkanImageBarrier(long texture, ImageState oldState, ImageState newState, int baseMip, int mipCount,
                              int baseLayer, int arrayLayers, EnumSet<ImageAspect> aspect) {
        this(texture, new VulkanMemoryBarrier(
                oldState.stage(),
                newState.stage(),
                oldState.access(),
                newState.access()
        ), oldState, newState, baseMip, mipCount, baseLayer, arrayLayers, aspect);
    }

    public VulkanImageBarrier(long texture, ImageState oldState, ImageState newState, EnumSet<ImageAspect> aspect) {
        this(texture, oldState, newState, 0, -1, 0, -1, aspect);
    }
}
