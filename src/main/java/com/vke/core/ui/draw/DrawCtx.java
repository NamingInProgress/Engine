package com.vke.core.ui.draw;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.data.Texture;

public record DrawCtx(RenderSystem system, CommandBuffer cmd, Texture target) {}
