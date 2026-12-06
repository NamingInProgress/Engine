package com.vke.core.rendering.pipeline;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.r.R;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.pipeline.Pipeline;
import com.vke.core.rendering.pipeline.driver.DeferredLightPassDriver;
import com.vke.core.rendering.pipeline.driver.DeferredPipelineDriver;
import com.vke.core.rendering.pipeline.driver.LoadPipelineDriver;
import com.vke.impl.rendering.driver.FullScreenDriver;
import com.vke.impl.rendering.driver.ShapePipelineDriver;

public class RenderPipelines {

    public static AssetHandle<? extends Pipeline> PIPELINE_DEFERRED = R.pipelines.get("vke:pipelines/deferred/deferred.pipeline.xml");
    public static AssetHandle<? extends Pipeline> PIPELINE_DEFERRED_LIGHT = R.pipelines.get("vke:pipelines/deferred/light_pass.pipeline.xml");
    public static AssetHandle<? extends Pipeline> PIPELINE_LOAD = R.pipelines.get("vke:pipelines/load.pipeline.xml");

    public static DeferredPipelineDriver DEFERRED;
    public static DeferredLightPassDriver DEFERRED_LIGHT_PASS;
    public static LoadPipelineDriver LOAD;
    public static FullScreenDriver IMAGE_TO_SCREEN;
    public static ShapePipelineDriver SHAPE;

    public static void init(RenderSystem context) {
        DEFERRED = new DeferredPipelineDriver(context, PIPELINE_DEFERRED);
        DEFERRED_LIGHT_PASS = new DeferredLightPassDriver(context, PIPELINE_DEFERRED_LIGHT);
        LOAD = new LoadPipelineDriver(context, PIPELINE_LOAD);
        IMAGE_TO_SCREEN = new FullScreenDriver(context);
        SHAPE = new ShapePipelineDriver(context);
    }

}
