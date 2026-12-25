package com.vke.api.rendering.abstraction.renderer;

import com.vke.api.rendering.FrameCounter;
import com.vke.api.rendering.abstraction.draw.VertexConsumerProvider;
import com.vke.api.rendering.abstraction.light.LightManager;
import com.vke.api.rendering.abstraction.renderer.data.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.data.FrameDataManager;
import com.vke.api.rendering2.renderer.data.MaterialManager;
import com.vke.api.rendering2.renderer.RenderingEncoder;
import com.vke.api.rendering.abstraction.renderer.data.TextureManager;
import com.vke.api.rendering.abstraction.renderer.swapchain.Swapchain;
import com.vke.core.Context;
import com.vke.core.ContextWrapper;

import java.nio.ByteBuffer;

public abstract class RenderSystem extends ContextWrapper {

    public RenderSystem(Context baseContext) {
        super(baseContext);
    }

    public abstract Renderer renderer();
    public abstract RenderDevice device();
    public abstract Swapchain swapchain();

    public abstract TextureManager textureManager();
    public abstract FrameDataManager frameDataManager();
    public abstract MaterialManager materialManager();
    public abstract LightManager lightManager();
    public abstract RenderResourceManager resourceManager();

    public abstract VertexConsumerProvider vcp();

    public abstract CommandBuffer getCurrentCommandBuffer();

    public abstract FrameCounter getFrameCounter();

    public abstract RenderingEncoder createRenderingEncoder(ByteBuffer buf);

    public abstract long windowHandle();

    public abstract boolean zZeroToOne();
    public abstract boolean flipImages();

}
