package com.vke.api.rendering.abstraction.renderer.shader;

import com.vke.api.assets.AssetHandle;

public record ShaderProgram(AssetHandle<Shader>[] shaders) {
    public int getShaderCount() {
        return this.shaders.length;
    }

}
