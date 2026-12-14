package com.vke.api.rendering.abstraction.renderer;

import com.vke.api.rendering2.renderer.textures.Sampler;
import com.vke.api.rendering2.renderer.mesh.StaticMesh;
import com.vke.core.mesh.Mesh;
import com.vke.utils.io.Disposable;

public interface RenderResourceManager extends Disposable {
    StaticMesh uploadStaticMesh(Mesh<?> mesh);
    Sampler samplerFromStringOrDefault(String samplerName);
    void registerSampler(String name, Sampler sampler);
}
