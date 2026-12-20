package com.vke.core.ui.style.bg;

import com.vke.api.assets.LazyAssetHandle;
import com.vke.api.assets.r.R;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.pipeline.RenderPipeline;
import com.vke.core.Identifier;
import com.vke.core.scene.service.SceneManager;
import com.vke.core.services2.Services;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.geometry.Clip;

import java.io.IOException;

public abstract class UsingAPipelineBackground implements Background {
    protected final LazyAssetHandle<RenderPipeline> pipeline;

    public UsingAPipelineBackground(String pipeline) {
        this(R.pipelines.get(pipeline));
    }

    public UsingAPipelineBackground(Identifier pipeline) {
        this(R.pipelines.get(pipeline));
    }

    public UsingAPipelineBackground(LazyAssetHandle<RenderPipeline> pipeline) {
        this.pipeline = pipeline;
    }

    @Override
    public void init(RenderSystem system) throws IOException {
        pipeline.assumeSafe(system);
        if (!pipeline.isAvailable()) {
            SceneManager sceneManager = system.service(Services.SCENE_MANAGER);
            Identifier sceneName = sceneManager.getCurrentScene().getName();
            throw new IOException("Asset bundle 'ui' not included in current scene " + sceneName + ". Please include said bundle.");
        }
    }

    @Override
    public void draw(DrawCtx draw, Clip[] clips, int length) {
        CommandBuffer cmd = draw.cmd();
        cmd.bindPipeline(pipeline);
        beginRendering(draw);
        cmd.bindDescriptorSets(pipeline);
        if (usesPushConstants()) {
            cmd.setPushConstants(pipeline);
        }
    }

    protected boolean usesPushConstants() {
        return false;
    }

    protected void beginRendering(DrawCtx draw) {
        draw.cmd().beginRendering(new CommandBuffer.RenderingInfo(CommandBuffer.AttachmentInfo.color(draw.target())));
    }
}
