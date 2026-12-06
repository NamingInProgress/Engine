package com.vke.impl.rendering.post;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.r.R;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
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

public class DepthRenderingPostEffect extends PostProcessEffect {

    private final AssetHandle<RenderPipeline> depthRenderHandle = R.pipelines.get("vke:pipelines/post/util/depth_render.pipeline.json");
    private CISResource depthTexRes;

    private GraphTexture depthTex;

    public DepthRenderingPostEffect(Identifier identifier, RenderSystem renderSystem, RenderPass renderPass) {
        super(identifier, renderSystem, renderPass);
    }

    @Override
    public void onInitialize() {
        try {
            RenderPipeline p = depthRenderHandle.acquire(renderSystem);
            this.depthTexRes = p.resource("u_DepthTex");
            this.depthTex = renderPass.searchInputTexture("depthIn");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public boolean autoStartRendering() {
        return false;
    }

    @Override
    public void draw(CommandBuffer cmd, GraphContext ctx, Texture colorInput, Texture colorOutput) {
        cmd.beginRendering(new CommandBuffer.RenderingInfo(CommandBuffer.AttachmentInfo.color(colorOutput)));
        cmd.bindPipeline(depthRenderHandle);

        depthTexRes.set(depthTex.extract(), Samplers.LINEAR);
        cmd.bindDescriptorSets(depthRenderHandle);

        DrawUtils.fullscreenTri(cmd);

        cmd.endRendering();
    }
}
