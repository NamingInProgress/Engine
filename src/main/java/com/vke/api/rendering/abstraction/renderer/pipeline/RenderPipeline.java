package com.vke.api.rendering.abstraction.renderer.pipeline;

import com.vke.api.rendering2.renderer.textures.Texture;

public interface RenderPipeline extends Pipeline {
    Texture getColorTarget(int index);
}
