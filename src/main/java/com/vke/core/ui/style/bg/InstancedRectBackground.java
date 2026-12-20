package com.vke.core.ui.style.bg;

import com.vke.api.assets.LazyAssetHandle;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.enums.buffer.BufferUsage;
import com.vke.api.rendering.abstraction.renderer.pipeline.RenderPipeline;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.buf.FieldArrayResource;
import com.vke.core.Identifier;
import com.vke.core.rendering.vulkan.buffers.MappedBuffer;
import com.vke.core.rendering.vulkan.command.VulkanCmdBuffers;
import com.vke.core.rendering.vulkan.descriptor.SharedBufferHandler;
import com.vke.core.rendering.vulkan.service.VulkanRenderSystem;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.geometry.Clip;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;

import java.io.IOException;
import java.nio.IntBuffer;

public abstract class InstancedRectBackground extends UsingAPipelineBackground {
    protected static final int[] INDICES = { 0, 1, 2, 2, 3, 0 };
    protected static MappedBuffer INDS_MAPPED;
    private static final String CLIP_BUFFER_NAME = "u_UiBgClipData";
    private static final String CLIP_BUFFER_CLIPS_NAME = "u_UiBgClipData.clips";

    private static FieldArrayResource clipRes;

    static {
        SharedBufferHandler.requestSharedBuffer(CLIP_BUFFER_NAME);
    }

    public InstancedRectBackground(String pipeline) {
        super(pipeline);
    }

    public InstancedRectBackground(Identifier pipeline) {
        super(pipeline);
    }

    public InstancedRectBackground(LazyAssetHandle<RenderPipeline> pipeline) {
        super(pipeline);
    }

    @Override
    public void init(RenderSystem system) throws IOException {
        super.init(system);

        clipRes = pipeline.assume(system).resource(CLIP_BUFFER_CLIPS_NAME);

        try(MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer inds = stack.ints(INDICES);

            //TODO: DANGEROUS DANGEROUS WARNING WARNING
            int indsSize = INDICES.length * Integer.BYTES;
            INDS_MAPPED = new MappedBuffer((VulkanRenderSystem) system, indsSize, BufferUsage.Bits.IBO.into());
            INDS_MAPPED.write(MemoryUtil.memAddress(inds), 0, indsSize);
        }
    }

    @Override
    public void draw(DrawCtx draw, Clip[] clips, int length) {
        super.draw(draw, clips, length);

        for (int i = 0; i < length; i++) {
            Clip clip = clips[i];
            clipRes.write(i, clip::putSelf);
        }

        ((VulkanCmdBuffers) draw.cmd()).bindIndexBuffer(INDS_MAPPED.getGpuBuffer(), 0);
    }
}
