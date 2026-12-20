package com.vke.impl.ui;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.scene.Scene;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.color.RgbColor;
import com.vke.core.rendering.graph2.GraphContext;
import com.vke.core.rendering.graph2.GraphTexture;
import com.vke.core.rendering.graph2.RenderGraph;
import com.vke.core.rendering.graph2.renderpass.RenderPass;
import com.vke.core.ui.Compositor;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.style.Stylesheet;
import com.vke.core.ui.style.WidgetProps;
import com.vke.core.ui.style.bg.Background;
import com.vke.core.ui.style.bg.GradientBackground;
import com.vke.core.ui.vdom.Props;
import com.vke.core.ui.widgets.Box;
import com.vke.core.ui.widgets.Widget;

import java.util.List;

public class UiTestScene extends Scene {
    private Compositor compositor;

    public UiTestScene(Identifier name, Context context) {
        super(name, context);
    }

    @Override
    public void onLoad() throws Exception {
        Background bg = new GradientBackground(RgbColor.RED, RgbColor.BLUE, List.of(
                new GradientBackground.ColorStop(0.3f, RgbColor.BLUE_VIOLET),
                new GradientBackground.ColorStop(0.6f, RgbColor.PURPLE)
        ), 45);

        compositor = new Compositor();
        Stylesheet stylesheet = new Stylesheet();
        stylesheet.with(Box.WIDTH.set(200));
        stylesheet.with(Box.HEIGHT.set(100));
        stylesheet.with(WidgetProps.BACKGROUND.set(bg));
        Widget root = new Box(compositor, new Props(stylesheet));
        compositor.setRoot(root);

        root.requestX(100);
        root.requestY(100);
    }

    @Override
    public void onPrepareRendering(GraphContext context) {
        super.onPrepareRendering(context);
        context.put("ui-scene", this);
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
