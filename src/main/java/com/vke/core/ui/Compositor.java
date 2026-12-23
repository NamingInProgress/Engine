package com.vke.core.ui;

import com.vke.core.ui.draw.widget.BackgroundInstancer;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.vdom.animation.Animator;
import com.vke.core.ui.vdom.widget.VirtualWidget;
import com.vke.core.ui.widgets.Widget;

public class Compositor {
    private final BackgroundInstancer backgroundInstancer;
    private final Animator animator;
    private Widget root;

    public Compositor() {
        this.backgroundInstancer = new BackgroundInstancer();
        this.animator = new Animator();
    }

    public BackgroundInstancer getBackgroundInstancer() {
        return backgroundInstancer;
    }

    private void setRoot(Widget root) {
        this.root = root;
    }

    public void draw(DrawCtx ctx) {
        backgroundInstancer.drawBackgrounds(ctx);
    }

    public Widget mount(VirtualWidget ui) {
        Widget widget = createWidget(ui);
        setRoot(widget);
        return widget;
    }

    public Widget createWidget(VirtualWidget virtual) {
        Widget widget = virtual.getType().createWidget(this);
        widget.setKey(virtual.getProps().getKey());
        widget.applyProps(virtual.getProps());
        return widget;
    }

    public Animator getAnimator() {
        return animator;
    }

    public void tick() {
        animator.tick();
    }
}
