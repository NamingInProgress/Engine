package com.vke.core.ui;

import com.vke.core.ui.draw.BackgroundInstancer;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.widgets.Widget;

public class Compositor {
    private final BackgroundInstancer backgroundInstancer;
    private Widget root;

    public Compositor() {
        this.backgroundInstancer = new BackgroundInstancer();
    }

    public BackgroundInstancer getBackgroundInstancer() {
        return backgroundInstancer;
    }

    public void setRoot(Widget root) {
        this.root = root;
    }

    public void draw(DrawCtx ctx) {
        backgroundInstancer.drawBackgrounds(ctx);
    }
}
