package com.vke.api.rendering2.renderer.shader;

import com.vke.utils.io.Disposable;

public interface Shader extends Disposable {
    ShaderType type();
}
