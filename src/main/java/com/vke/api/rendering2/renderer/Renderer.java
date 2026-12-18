package com.vke.api.rendering2.renderer;

import com.vke.api.rendering2.RenderSystem;
import com.vke.utils.io.Disposable;

public interface Renderer extends Disposable {
    RenderSystem renderSystem();
}
