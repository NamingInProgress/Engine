package com.vke.core.ui.draw.widget.bg;

import com.vke.api.assets.LazyAssetHandle;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.api.rendering.abstraction.renderer.enums.buffer.BufferUsage;
import com.vke.api.rendering.abstraction.renderer.pipeline.Pipeline;
import com.vke.api.rendering.abstraction.renderer.pipeline.RenderPipeline;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.buf.FieldArrayResource;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.buf.ValueResource;
import com.vke.core.Identifier;
import com.vke.core.rendering.vulkan.buffers.MappedBuffer;
import com.vke.core.rendering.vulkan.command.VulkanCmdBuffers;
import com.vke.core.rendering.vulkan.descriptor.SharedBufferHandler;
import com.vke.core.rendering.vulkan.service.VulkanRenderSystem;
import com.vke.core.ui.draw.widget.BackgroundInstancer;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.geometry.Clip;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.nio.IntBuffer;

public abstract class InstancedRectBackgroundRenderer extends UsingAPipelineBackgroundRenderer {
    protected static final int[] INDICES = { 0, 1, 2, 2, 3, 0 };
    protected static MappedBuffer INDS_MAPPED;
    private static final String CLIP_BUFFER_NAME = "u_UiBgClipData";
    private static final String CLIP_BUFFER_CLIPS_NAME = "u_UiBgClipData.clips";
    private static final String RESOLUTION_NAME = "resolution";

    private static FieldArrayResource clipRes;
    private static ValueResource resolutionRes;

    static {
        SharedBufferHandler.requestSharedBuffer(CLIP_BUFFER_NAME);
    }

    public InstancedRectBackgroundRenderer(String pipeline) {
        super(pipeline);
    }

    public InstancedRectBackgroundRenderer(Identifier pipeline) {
        super(pipeline);
    }

    public InstancedRectBackgroundRenderer(LazyAssetHandle<RenderPipeline> pipeline) {
        super(pipeline);
    }

    @Override
    public void init(RenderSystem system) {
        super.init(system);

        Pipeline pl = pipeline.assume(system);
        clipRes = pl.resource(CLIP_BUFFER_CLIPS_NAME);
        resolutionRes = pl.resource(RESOLUTION_NAME);

        try(MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer inds = stack.ints(INDICES);

            //TODO: DANGEROUS DANGEROUS WARNING WARNING
            int indsSize = INDICES.length * Integer.BYTES;
            INDS_MAPPED = new MappedBuffer((VulkanRenderSystem) system, indsSize, BufferUsage.Bits.IBO.into());
            INDS_MAPPED.write(MemoryUtil.memAddress(inds), 0, indsSize);
        }
    }

    @Override
    public void draw(DrawCtx draw, BackgroundInstancer.Instance[] instances, int length) {
        Texture target = draw.target();
        resolutionRes.write(slice -> slice.float2(target.width(), target.height()));

        super.draw(draw, instances, length);

        for (int i = 0; i < length; i++) {
            Clip clip = instances[i].clip();
            clipRes.write(i, clip::putSelf);
        }

        ((VulkanCmdBuffers) draw.cmd()).bindIndexBuffer(INDS_MAPPED.getGpuBuffer(), 0);
    }

    @Override
    protected boolean usesPushConstants() {
        return true;
    }
}
