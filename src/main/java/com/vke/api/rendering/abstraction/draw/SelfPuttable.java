package com.vke.api.rendering.abstraction.draw;

import com.vke.api.rendering2.renderer.RenderingEncoder;

public interface SelfPuttable {
    void putSelf(RenderingEncoder buf);
}
