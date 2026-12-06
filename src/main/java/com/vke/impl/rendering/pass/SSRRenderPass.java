package com.vke.impl.rendering.pass;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.r.R;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.api.rendering.abstraction.renderer.pipeline.RenderPipeline;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.other.CISResource;
import com.vke.core.color.RgbColor;
import com.vke.core.rendering.Samplers;
import com.vke.core.rendering.graph2.GraphContext;
import com.vke.core.rendering.graph2.GraphTexture;
import com.vke.core.rendering.graph2.RenderGraph;
import com.vke.core.rendering.graph2.renderpass.RenderPass;
import com.vke.core.rendering.rp.RenderingCollector;
import com.vke.utils.DrawUtils;

import java.io.IOException;
import java.util.List;

public class SSRRenderPass extends RenderPass {

    private static final AssetHandle<RenderPipeline> SSR_PIPELINE = R.pipelines.get("vke:pipelines/util/pbr/ssr.pipeline.xml");
    private CISResource u_ColorTex, u_NormalTex, u_DepthTex;

    private final GraphTexture colorIn, normalIn, depthIn;
    private final GraphTexture colorOut;

    public SSRRenderPass(RenderSystem sys, RenderGraph graph, Def def) {
        super(sys, graph, def);

        this.colorIn = searchInputTexture("colorIn");
        this.normalIn = searchInputTexture("normalIn");
        this.depthIn = searchInputTexture("depthIn");

        this.colorOut = searchOutputTexture("colorOut");
    }

    @Override
    public void onLoad() {
        try {
            RenderPipeline p = SSR_PIPELINE.acquire(sys);
            u_ColorTex = p.resource("u_ColorTex");
            u_NormalTex = p.resource("u_NormalTex");
            u_DepthTex = p.resource("u_DepthTex");
        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void execute(CommandBuffer cmd, GraphContext context) {
        Texture colorTex = colorIn.extract();
        Texture normalTex = normalIn.extract();
        Texture depthTex = depthIn.extract();

        colorTex.useInShader();
        normalTex.useInShader();
        depthTex.useInShader();

        beginRendering(cmd, List.of(colorOut), RgbColor.VKE);

        u_ColorTex.set(colorTex, Samplers.LINEAR);
        u_NormalTex.set(normalTex, Samplers.LINEAR);
        u_DepthTex.set(depthTex, Samplers.LINEAR);

        cmd.bindPipeline(SSR_PIPELINE);
        cmd.bindDescriptorSets(SSR_PIPELINE);

        DrawUtils.fullscreenTri(cmd);

        cmd.endRendering();
    }

}
