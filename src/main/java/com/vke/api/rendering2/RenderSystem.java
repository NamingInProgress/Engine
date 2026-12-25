package com.vke.api.rendering2;

import com.vke.api.rendering2.renderer.RenderDevice;
import com.vke.api.rendering2.service.Renderer;
import com.vke.core.Context;
import com.vke.core.ContextWrapper;
import com.vke.core.rendering2.vulkan.FrameCounter;

public abstract class RenderSystem extends ContextWrapper {
    public RenderSystem(Context baseContext) {
        super(baseContext);
    }

    public abstract Renderer renderer();
    public abstract RenderDevice device();
    public abstract FrameCounter frameCounter();
}
