package com.vke.api.rendering2.window;

import com.vke.api.rendering2.RenderSystem;
import com.vke.api.window2.Window;

public interface WindowRendererBridge {
    <T extends Surface> T getSurface(RenderSystem sys, Window window);
}