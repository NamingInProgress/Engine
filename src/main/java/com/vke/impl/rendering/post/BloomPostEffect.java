package com.vke.impl.rendering.post;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.r.R;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.api.rendering.abstraction.renderer.enums.LoadOp;
import com.vke.api.rendering.abstraction.renderer.enums.StoreOp;
import com.vke.api.rendering.abstraction.renderer.enums.texture.Format;
import com.vke.api.rendering.abstraction.renderer.pipeline.RenderPipeline;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.other.CISResource;
import com.vke.core.Identifier;
import com.vke.core.rendering.Samplers;
import com.vke.core.rendering.graph2.GraphContext;
import com.vke.core.rendering.graph2.GraphTexture;
import com.vke.core.rendering.graph2.renderpass.RenderPass;
import com.vke.core.rendering.post.PostProcessEffect;
import com.vke.utils.DrawUtils;

import java.io.IOException;
import java.util.List;

public class BloomPostEffect extends PostProcessEffect {
    private final AssetHandle<RenderPipeline> highlightExtractHandle = R.pipelines.get("vke:pipelines/post/bloom/bloom_highlight_extract.pipeline.xml");
    private RenderPipeline highlightExtract;
    private CISResource highlightInTexture;

    private final AssetHandle<RenderPipeline> downscaleHandle = R.pipelines.get("vke:pipelines/post/bloom/bloom_downscale.pipeline.xml");
    private RenderPipeline downscale;
    private CISResource downscaleInTexture;

    private final AssetHandle<RenderPipeline> upscaleHandle = R.pipelines.get("vke:pipelines/post/bloom/bloom_upscale.pipeline.xml");
    private RenderPipeline upscale;
    private CISResource upscaleInTexture;

    private final AssetHandle<RenderPipeline> combineHandle = R.pipelines.get("vke:pipelines/post/bloom/bloom_combine.pipeline.xml");
    private RenderPipeline combine;
    private CISResource combineInOriginal;
    private CISResource combineInBloom;

    private GraphTexture highlighted;
    private GraphTexture downsample1;
    private GraphTexture downsample2;
    private GraphTexture downsample3;
    private GraphTexture downsample4;

    public BloomPostEffect(Identifier identifier, RenderSystem renderSystem, RenderPass renderPass) {
        super(identifier, renderSystem, renderPass);

        RenderPass.Def def = renderPass.getDefinition();
        def.allocateOutputTextures(5);
        def.addOutputTexture(new RenderPass.OutputTextureDef("bloomHighlightExtracted", null, RenderPass.TextureType.COLOR, Format.RGBA16F, 0, 0, 1));
        def.addOutputTexture(new RenderPass.OutputTextureDef("bloomDownsample1", null, RenderPass.TextureType.COLOR, Format.RGBA16F, 0, 0, 0.5f));
        def.addOutputTexture(new RenderPass.OutputTextureDef("bloomDownsample2", null, RenderPass.TextureType.COLOR, Format.RGBA16F, 0, 0, 0.25f));
        def.addOutputTexture(new RenderPass.OutputTextureDef("bloomDownsample3", null, RenderPass.TextureType.COLOR, Format.RGBA16F, 0, 0, 0.125f));
        def.addOutputTexture(new RenderPass.OutputTextureDef("bloomDownsample4", null, RenderPass.TextureType.COLOR, Format.RGBA16F, 0, 0, 0.0625f));
    }

    @Override
    public boolean autoStartRendering() {
        return false;
    }

    @Override
    public void onInitialize() {
        try {
            this.highlightExtract = highlightExtractHandle.acquire(renderSystem);
            this.highlightInTexture = highlightExtract.resource("u_InTex");

            this.downscale = downscaleHandle.acquire(renderSystem);
            this.downscaleInTexture = downscale.resource("u_InTex");

            this.upscale = upscaleHandle.acquire(renderSystem);
            this.upscaleInTexture = upscale.resource("u_InTex");

            this.combine = combineHandle.acquire(renderSystem);
            this.combineInOriginal = combine.resource("u_Original");
            this.combineInBloom = combine.resource("u_Blurred");
        } catch (IOException e) {
            renderSystem.throwException(e, "Bloom Post Effect");
        }

        highlighted = renderPass.searchOutputTexture("bloomHighlightExtracted");
        downsample1 = renderPass.searchOutputTexture("bloomDownsample1");
        downsample2 = renderPass.searchOutputTexture("bloomDownsample2");
        downsample3 = renderPass.searchOutputTexture("bloomDownsample3");
        downsample4 = renderPass.searchOutputTexture("bloomDownsample4");
    }

    @Override
    public void draw(CommandBuffer cmd, GraphContext ctx, Texture colorInput, Texture colorOutput) {
        Texture highlighted = this.highlighted.extract();
        Texture downsample1 = this.downsample1.extract();
        Texture downsample2 = this.downsample2.extract();
        Texture downsample3 = this.downsample3.extract();
        Texture downsample4 = this.downsample4.extract();

        // HIGHLIGHT
        cmd.beginRendering(new CommandBuffer.RenderingInfo(List.of(
                new CommandBuffer.AttachmentInfo(highlighted, LoadOp.CLEAR, StoreOp.STORE, new float[]{0.2f, 0.3f, 0.3f, 1.0f})
        ), null));

        cmd.bindPipeline(highlightExtractHandle);
        highlightInTexture.set(colorInput, Samplers.LINEAR);
        cmd.bindDescriptorSets(highlightExtractHandle);
        DrawUtils.fullscreenTri(cmd);

        cmd.endRendering();

        // DS1
        highlighted.useInShader();

        cmd.beginRendering(new CommandBuffer.RenderingInfo(List.of(
                new CommandBuffer.AttachmentInfo(downsample1, LoadOp.CLEAR, StoreOp.STORE, new float[]{0.2f, 0.3f, 0.3f, 1.0f})
        ), null));

        cmd.bindPipeline(downscaleHandle);
        //downscaleInTexture.nextWrite();
        downscaleInTexture.set(highlighted, Samplers.LINEAR);
        cmd.bindDescriptorSets(downscaleHandle);
        DrawUtils.fullscreenTri(cmd);

        cmd.endRendering();

        // DS2
        downsample1.useInShader();

        cmd.beginRendering(new CommandBuffer.RenderingInfo(List.of(
                new CommandBuffer.AttachmentInfo(downsample2, LoadOp.CLEAR, StoreOp.STORE, new float[]{0.2f, 0.3f, 0.3f, 1.0f})
        ), null));

        cmd.bindPipeline(downscaleHandle);
        //downscaleInTexture.nextWrite();
        downscaleInTexture.set(downsample1, Samplers.LINEAR);
        cmd.bindDescriptorSets(downscaleHandle);
        DrawUtils.fullscreenTri(cmd);

        cmd.endRendering();

//        // DS3
//        downsample2.useInShader();
//
//        cmd.beginRendering(new CommandBuffer.RenderingInfo(List.of(
//                new CommandBuffer.AttachmentInfo(downsample3, LoadOp.CLEAR, StoreOp.STORE, new float[]{0.2f, 0.3f, 0.3f, 1.0f})
//        ), null));
//
//        cmd.bindPipeline(downscaleHandle);
//        downscaleInTexture.nextWrite();
//        downscaleInTexture.set(downsample2, Samplers.LINEAR);
//        cmd.bindDescriptorSets(downscaleHandle);
//        DrawUtils.fullscreenTri(cmd);
//
//        cmd.endRendering();
//
//        // DS4
//        downsample3.useInShader();
//
//        cmd.beginRendering(new CommandBuffer.RenderingInfo(List.of(
//                new CommandBuffer.AttachmentInfo(downsample4, LoadOp.CLEAR, StoreOp.STORE, new float[]{0.2f, 0.3f, 0.3f, 1.0f})
//        ), null));
//
//        cmd.bindPipeline(downscaleHandle);
//        downscaleInTexture.nextWrite();
//        downscaleInTexture.set(downsample3, Samplers.LINEAR);
//        cmd.bindDescriptorSets(downscaleHandle);
//        DrawUtils.fullscreenTri(cmd);
//
//        cmd.endRendering();
//
//        downsample4.useInShader();
//
//        // UPSCALE 4->3
//        cmd.beginRendering(new CommandBuffer.RenderingInfo(List.of(
//                new CommandBuffer.AttachmentInfo(downsample3, LoadOp.LOAD, StoreOp.STORE, new float[]{0.2f, 0.3f, 0.3f, 1.0f})
//        ), null));
//
//        cmd.bindPipeline(upscaleHandle);
//        upscaleInTexture.set(downsample4, Samplers.LINEAR);
//        cmd.bindDescriptorSets(upscaleHandle);
//        DrawUtils.fullscreenTri(cmd);
//
//        cmd.endRendering();
//
//        // UPSCALE 3->2
//        downsample3.useInShader();
//
//        cmd.beginRendering(new CommandBuffer.RenderingInfo(List.of(
//                new CommandBuffer.AttachmentInfo(downsample2, LoadOp.LOAD, StoreOp.STORE, new float[]{0.2f, 0.3f, 0.3f, 1.0f})
//        ), null));
//
//        cmd.bindPipeline(upscaleHandle);
//        upscaleInTexture.nextWrite();
//        upscaleInTexture.set(downsample3, Samplers.LINEAR);
//        cmd.bindDescriptorSets(upscaleHandle);
//        DrawUtils.fullscreenTri(cmd);
//
//        cmd.endRendering();

        // UPSCALE 2->1
        downsample2.useInShader();

        cmd.beginRendering(new CommandBuffer.RenderingInfo(List.of(
                new CommandBuffer.AttachmentInfo(downsample1, LoadOp.LOAD, StoreOp.STORE, new float[]{0.2f, 0.3f, 0.3f, 1.0f})
        ), null));

        cmd.bindPipeline(upscaleHandle);
        //upscaleInTexture.nextWrite();
        upscaleInTexture.set(downsample2, Samplers.LINEAR);
        cmd.bindDescriptorSets(upscaleHandle);
        DrawUtils.fullscreenTri(cmd);

        cmd.endRendering();

        // COMBINE
        downsample1.useInShader();

        cmd.beginRendering(new CommandBuffer.RenderingInfo(List.of(
                new CommandBuffer.AttachmentInfo(colorOutput, LoadOp.CLEAR, StoreOp.STORE, new float[]{0.2f, 0.3f, 0.3f, 1.0f})
        ), null));

        cmd.bindPipeline(combineHandle);
        combineInBloom.set(downsample1, Samplers.LINEAR);
        combineInOriginal.set(colorInput, Samplers.LINEAR);
        cmd.bindDescriptorSets(combineHandle);
        DrawUtils.fullscreenTri(cmd);

        cmd.endRendering();
    }

}
