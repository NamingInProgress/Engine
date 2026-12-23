package com.vke.impl.ui;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.scene.Scene;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.rendering.graph2.GraphContext;
import com.vke.core.rendering.graph2.GraphTexture;
import com.vke.core.rendering.graph2.RenderGraph;
import com.vke.core.rendering.graph2.renderpass.RenderPass;
import com.vke.core.ui.Compositor;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.geometry.Clip;
import com.vke.core.ui.signal.RWSignal;
import com.vke.core.ui.signal.Signals;
import com.vke.core.ui.style.Stylesheet;
import com.vke.core.ui.style.WidgetProps;
import com.vke.core.ui.draw.widget.bg.Backgrounds;
import com.vke.core.ui.draw.widget.bg.GradientBackground;
import com.vke.core.ui.vdom.animation.Easing;
import com.vke.core.ui.vdom.animation.Transition;
import com.vke.core.ui.vdom.widget.VirtualWidget;
import com.vke.core.ui.widgets.Widget;

import java.util.List;

import static com.vke.core.ui.Units.*;
import static com.vke.core.ui.Widgets.*;

public class UiTestScene extends Scene {
    private Compositor compositor;

    public UiTestScene(Identifier name, Context context) {
        super(name, context);
    }

    @Override
    public void onLoad() throws Exception {
        compositor = new Compositor();

        RWSignal<String> text = Signals.rw("Hello World");
        RWSignal<Float> angle = Signals.rw(0f);

        RWSignal<Float> rad1 = Signals.rw(0f);
        RWSignal<Float> rad2 = Signals.rw(200f);

        Stylesheet sheet = new Stylesheet()
                .with(WidgetProps.BACKGROUND.set(Backgrounds.GRADIENT))
                .with(GradientBackground.ANGLE.set(angle))

                .with(WidgetProps.RADIUS_BL_X.set(rad1))
                .with(WidgetProps.RADIUS_BL_Y.set(rad1))
                .with(WidgetProps.RADIUS_TR_X.set(rad1))
                .with(WidgetProps.RADIUS_TR_Y.set(rad1))

                .with(WidgetProps.RADIUS_BR_X.set(rad2))
                .with(WidgetProps.RADIUS_BR_Y.set(rad2))
                .with(WidgetProps.RADIUS_TL_X.set(rad2))
                .with(WidgetProps.RADIUS_TL_Y.set(rad2))

                .with(Transition.on(GradientBackground.ANGLE, s(2), Easing.SIN))
                .with(Transition.on(WidgetProps.RADIUS_TL_X, s(2), Easing.BOUNCE_OUT))
                .with(Transition.on(WidgetProps.RADIUS_TR_X, s(2), Easing.BOUNCE_OUT))
                .with(Transition.on(WidgetProps.RADIUS_BR_X, s(2), Easing.BOUNCE_OUT))
                .with(Transition.on(WidgetProps.RADIUS_BL_X, s(2), Easing.BOUNCE_OUT))
                .with(Transition.on(WidgetProps.RADIUS_TL_Y, s(2), Easing.BOUNCE_OUT))
                .with(Transition.on(WidgetProps.RADIUS_TR_Y, s(2), Easing.BOUNCE_OUT))
                .with(Transition.on(WidgetProps.RADIUS_BR_Y, s(2), Easing.BOUNCE_OUT))
                .with(Transition.on(WidgetProps.RADIUS_BL_Y, s(2), Easing.BOUNCE_OUT));

        VirtualWidget ui = label(text, sheet);

        RWSignal<List<String>> items = Signals.rw(List.of());
        VirtualWidget ui2 = row(each(items, item -> label(item, keyed(item))));

        Widget mounted = compositor.mount(ui);
        Clip clip = mounted.getClip();
        clip.x = 100;
        clip.y = 100;
        clip.w = 500;
        clip.h = 400;

        angle.set(5f);

        rad1.set(200f);
        rad2.set(0f);
    }

    @Override
    public void onPrepareRendering(GraphContext context) {
        super.onPrepareRendering(context);
        context.put("ui-scene", this);
        compositor.tick();
    }

    public static class RP extends RenderPass {
        private GraphTexture colorOut;

        public RP(RenderSystem sys, RenderGraph graph, Def def) {
            super(sys, graph, def);
        }

        @Override
        public void onLoad() {
            colorOut = searchOutputTexture("colorOut");
        }

        @Override
        public void execute(CommandBuffer cmd, GraphContext context) {
            DrawCtx ctx = new DrawCtx(sys, cmd, colorOut.extract());
            UiTestScene scene = context.get("ui-scene");
            scene.compositor.draw(ctx);
        }
    }
}
