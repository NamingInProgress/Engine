package com.vke.api.rendering2;

import com.vke.api.rendering2.renderer.RenderDevice;
import com.vke.core.Context;
import com.vke.core.ContextWrapper;

public abstract class RenderSystem extends ContextWrapper {
    public RenderSystem(Context baseContext) {
        super(baseContext);
    }

    public abstract RenderDevice device();
}
