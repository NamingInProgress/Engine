package com.vke.core.ui.draw.widget.bg;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.pipeline.RenderPipeline;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.buf.FieldArrayResource;
import com.vke.core.color.RgbColor;
import com.vke.core.ui.draw.widget.BackgroundInstancer;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.vdom.Binder;
import com.vke.core.ui.vdom.Prop;

public class SolidBackground implements Background {
    private static final Renderer RENDERER = new Renderer();

    public static final Prop<RgbColor> COLOR = Prop.interpolatableProp("color", RgbColor.WHITE, Prop.VISUAL);

    private RgbColor color;

    public SolidBackground() {
        this.color = RgbColor.GAINSBORO;
    }

    public RgbColor getColor() {
        return color;
    }

    @Override
    public BackgroudnRenderer getRenderer() {
        return RENDERER;
    }

    @Override
    public void onBind(Binder binder) {
        binder.bind(COLOR, c -> color = c);
    }

    @Override
    public void onUnbind(Binder binder) {
        binder.unbind(COLOR);
    }

    private static class Renderer extends InstancedRectBackgroundRenderer {
        private static FieldArrayResource colorRes;

        public Renderer() {
            super("vke:pipelines/bg/solid.pipeline.xml");
        }

        @Override
        public void init(RenderSystem system) {
            super.init(system);

            RenderPipeline pl = pipeline.assume(system);
            colorRes = pl.resource("u_UiBgSolidData.solids");
        }

        @Override
        public boolean isInit() {
            return colorRes != null;
        }

        @Override
        public void draw(DrawCtx draw, BackgroundInstancer.Instance[] instances, int length) {
            super.draw(draw, instances, length);

            for (int i = 0; i < length; i++) {
                Background background = instances[i].background();
                //better safe than sorry!
                if (background instanceof SolidBackground solid) {
                    colorRes.write(i, solid.color::putSelf);
                }
            }

            CommandBuffer cmd = draw.cmd();
            cmd.drawIndexed(INDICES.length, length, 0, 0, 0);
            cmd.endRendering();
        }
    }
}
