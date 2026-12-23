package com.vke.core.ui.draw.widget;

import com.vke.api.rendering.abstraction.renderer.RenderDevice;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.pipeline.RenderPipeline;
import com.vke.api.rendering.abstraction.renderer.shader.ShaderProgram;
import com.vke.api.rendering.vulkan.pipeline.RenderPipelineData;
import com.vke.core.ui.draw.widget.bg.Background;
import com.vke.core.ui.draw.widget.border.Border;

public class UiPipelineManager {
    public RenderPipeline acquireBorderBackgroundPipeline(Background.BackgroudnRenderer background, Border.BorderRenderer border) {

    }

    private RenderPipeline buildBorderBackgroundPipeline(RenderSystem system) {
        RenderDevice device = system.device();

        ShaderProgram shaders = new ShaderProgram();
        RenderPipelineData plData = new RenderPipelineData();
        plData.shaders = shaders;
        return device.createRenderPipeline(plData);
    }
}
