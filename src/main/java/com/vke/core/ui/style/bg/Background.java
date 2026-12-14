package com.vke.core.ui.style.bg;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.core.ui.geometry.Clip;

import java.io.IOException;

public interface Background {
    void init(RenderSystem system) throws IOException;

    void draw(RenderSystem system, CommandBuffer cmd, Clip clip);
}
