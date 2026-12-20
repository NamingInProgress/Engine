package com.vke.core.ui.style.bg;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.services2.Lifecycle;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.geometry.Clip;

import java.io.IOException;

public interface Background {
    void init(RenderSystem system) throws IOException;
    boolean isInit();

    void draw(DrawCtx draw, Clip[] clips, int length);

    BackgroundKey getKey();

    static BackgroundKey getKey(Background background) {
        if (background == null) {
            return BackgroundKey.NULL_KEY;
        }
        return background.getKey();
    }
}
