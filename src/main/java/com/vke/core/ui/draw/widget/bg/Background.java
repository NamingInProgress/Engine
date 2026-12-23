package com.vke.core.ui.draw.widget.bg;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.core.ui.draw.widget.BackgroundInstancer;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.vdom.WidgetComponent;

public interface Background extends WidgetComponent {
    BackgroudnRenderer getRenderer();

    interface BackgroudnRenderer {
        void init(RenderSystem system);
        boolean isInit();

        void draw(DrawCtx draw, BackgroundInstancer.Instance[] instances, int length);
    }
}
