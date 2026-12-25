package com.vke.api.rendering2.renderer.target;

import com.vke.api.rendering2.renderer.textures.Texture;
import com.vke.core.rendering2.target.service.RenderTargetManager;
import com.vke.utils.io.Disposable;

public abstract class RenderTarget implements Disposable {
    protected final RenderTargetManager tm;

    private int priority = 0;
    private boolean enabled;

    public RenderTarget(RenderTargetManager tm) {
        this.tm = tm;
    }

    public void setPriority(int prio) {
        this.priority = prio;
    }

    public int getPriority() {
        return this.priority;
    }

    public boolean isEnabled() {
        return enabled;
    }

    public void setEnabled(boolean enabled) {
        this.enabled = enabled;
        tm.setEnabled(this, enabled);
    }

    public abstract Texture renderTarget();
}
