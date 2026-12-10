package com.vke.core.rendering.vulkan.service;

import com.vke.api.rendering.FrameCounter;
import com.vke.api.rendering.abstraction.draw.VertexConsumerProvider;
import com.vke.api.rendering.abstraction.light.LightManager;
import com.vke.api.rendering.abstraction.renderer.RenderResourceManager;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.data.MaterialManager;
import com.vke.api.rendering.abstraction.renderer.data.RenderingEncoder;
import com.vke.core.Context;
import com.vke.core.rendering.bytesink.VulkanRenderingEncoder;
import com.vke.core.rendering.vulkan.buffers.premade.slice.BufferSlice;
import com.vke.core.rendering.vulkan.command.VulkanCmdBuffers;
import com.vke.core.rendering.vulkan.draw.VulkanFrameDataManager;
import com.vke.core.rendering.texture.VulkanTextureManager;
import com.vke.core.rendering.vulkan.device.VulkanRenderDevice;
import com.vke.core.rendering.vulkan.swapchain.VulkanSwapchain;

import java.nio.ByteBuffer;

public class VulkanRenderSystem extends RenderSystem {
    private final long windowHandle;
    private final VulkanRenderer renderer;

    public VulkanRenderSystem(Context baseContext, VulkanRenderer renderer) {
        super(baseContext);
        this.renderer = renderer;
        this.windowHandle = getEngine().getWindow().id().value();
    }

    @Override
    public VulkanRenderer renderer() {
        return this.renderer;
    }

    @Override
    public VulkanRenderDevice device() {
        return this.renderer.device;
    }

    @Override
    public VulkanSwapchain swapchain() {
        return this.renderer.swapchain;
    }

    @Override
    public VulkanTextureManager textureManager() {
        return this.renderer.textureManager();
    }

    @Override
    public VulkanFrameDataManager frameDataManager() {
        return this.renderer.frameDataManager();
    }

    @Override
    public MaterialManager materialManager() {
        return this.renderer.getMaterialManager();
    }

    @Override
    public LightManager lightManager() {
        return this.renderer.getLightManager();
    }

    @Override
    public RenderResourceManager resourceManager() {
        return this.renderer.resourceManager();
    }

    @Override
    public VertexConsumerProvider vcp() {
        return this.renderer.getVertexConsumerProvider();
    }


    @Override
    public VulkanCmdBuffers getCurrentCommandBuffer() {
        return this.renderer.frameData.cmd();
    }

    @Override
    public FrameCounter getFrameCounter() {
        return this.renderer.frameCounter;
    }

    @Override
    public RenderingEncoder createRenderingEncoder(ByteBuffer buf) {
        return new VulkanRenderingEncoder(this, buf);
    }


    @Override
    public long windowHandle() {
        return this.windowHandle;
    }

    @Override
    public boolean zZeroToOne() {
        return true;
    }

    @Override
    public boolean flipImages() {
        return true;
    }
}
