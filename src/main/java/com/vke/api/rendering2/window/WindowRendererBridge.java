package com.vke.api.rendering2.window;

import com.vke.api.rendering2.renderer.Renderer;
import com.vke.api.window2.Window;

public interface WindowRendererBridge {
    <T extends Surface> T getSurface(Renderer renderer, Window window);
}