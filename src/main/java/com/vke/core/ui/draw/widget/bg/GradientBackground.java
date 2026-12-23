package com.vke.core.ui.draw.widget.bg;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.data.RenderingEncoder;
import com.vke.api.rendering.abstraction.renderer.pipeline.Pipeline;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.buf.FieldArrayResource;
import com.vke.core.color.RgbColor;
import com.vke.core.ui.draw.widget.BackgroundInstancer;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.vdom.Binder;
import com.vke.core.ui.vdom.Prop;
import com.vke.core.ui.vdom.animation.Interpolator;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;

public class GradientBackground implements Background {
    private static final Renderer RENDERER = new Renderer();

    public static final Prop<RgbColor> FROM = Prop.interpolatableProp("from", RgbColor.WHITE, Prop.VISUAL);
    public static final Prop<RgbColor> TO = Prop.interpolatableProp("to", RgbColor.BLACK, Prop.VISUAL);
    public static final Prop<List<ColorStop>> STOPS = new Prop<>("stops", List.of(), Prop.VISUAL, new ColorStopsInterpolator());
    public static final Prop<Float> ANGLE = Prop.floatProp("angle", Prop.VISUAL);

    private RgbColor from, to;
    private List<ColorStop> colorStops;
    private float angle;

    public GradientBackground() {
        this.from = RgbColor.GAINSBORO;
        this.to = RgbColor.FIREBRICK;
        this.colorStops = List.of();
        this.angle = 0;
    }

    @Override
    public void onBind(Binder binder) {
        binder.bind(FROM, c -> from = c);
        binder.bind(TO, c -> to = c);
        binder.bind(STOPS, s -> colorStops = s);
        binder.bind(ANGLE, a -> angle = a);
    }

    @Override
    public void onUnbind(Binder binder) {
        binder.unbind(FROM);
        binder.unbind(TO);
        binder.unbind(STOPS);
        binder.unbind(ANGLE);
    }

    public RgbColor getFrom() {
        return from;
    }

    public RgbColor getTo() {
        return to;
    }

    public List<ColorStop> getColorStops() {
        return colorStops;
    }


    public float getAngle() {
        return angle;
    }

    @Override
    public BackgroudnRenderer getRenderer() {
        return RENDERER;
    }


    private void putSelf(RenderingEncoder enc, int stopOffset) {
        from.putSelf(enc);
        to.putSelf(enc);
        enc.float1(angle);
        enc.int1(colorStops.size());
        enc.int1(stopOffset);
    }

    public record ColorStop(float pos, RgbColor color) {
        public void putSelf(RenderingEncoder enc) {
            color.putSelf(enc);
            enc.float1(pos);
        }
    }

    private static class Renderer extends InstancedRectBackgroundRenderer {
        private FieldArrayResource gradientRes;
        private FieldArrayResource stopsRes;

        public Renderer() {
            super("vke:pipelines/bg/gradient.pipeline.xml");
        }

        @Override
        public void init(RenderSystem system) {
            super.init(system);

            Pipeline pl = pipeline.assume(system);
            gradientRes = pl.resource("u_UiBgGradientData.gradients");
            stopsRes = pl.resource("u_GradientBuffer.stops");
        }

        @Override
        public boolean isInit() {
            return gradientRes != null;
        }

        @Override
        public void draw(DrawCtx draw, BackgroundInstancer.Instance[] instances, int length) {
            super.draw(draw, instances, length);

            int nextStop = 0;
            for (int i = 0; i < length; i++) {
                if (!(instances[i].background() instanceof GradientBackground gradient)) {
                    continue;
                }

                final int stopOffset = nextStop;
                gradientRes.write(i, enc -> gradient.putSelf(enc, stopOffset));

                for (ColorStop stop : gradient.colorStops) {
                    stopsRes.write(nextStop, stop::putSelf);
                    nextStop++;
                }
            }

            CommandBuffer cmd = draw.cmd();
            cmd.drawIndexed(INDICES.length, length, 0, 0, 0);
            cmd.endRendering();
        }
    }

    private static class ColorStopsInterpolator implements Interpolator<List<ColorStop>> {
        @Override
        public List<ColorStop> interpolate(List<ColorStop> base, List<ColorStop> target, @Nullable List<ColorStop> potentialInstance, float t) {
            if (t <= 0f) {
                return base;
            }
            if (t >= 1f) {
                return target;
            }
            if (base.isEmpty() || target.isEmpty()) {
                return t > 0.5f ? target : base;
            }

            List<ColorStop> result = potentialInstance;
            if (result == null) {
                result = new ArrayList<>();
            }

            int count = Math.max(base.size(), target.size());
            for (int i = 0; i < count; i++) {
                ColorStop a = base.get(Math.min(i, base.size() - 1));
                ColorStop b = target.get(Math.min(i, target.size() - 1));

                float pos = Interpolator.FLOAT.interpolate(a.pos(), b.pos(), null, t);

                RgbColor reusableColor = null;
                if (i < result.size()) {
                    reusableColor = result.get(i).color();
                }
                RgbColor color = a.color().getInterpolator().interpolate(a.color(), b.color(), reusableColor, t);

                ColorStop stop = new ColorStop(pos, color);
                if (i < result.size()) {
                    result.set(i, stop);
                } else {
                    result.add(stop);
                }
            }
            result.subList(count, result.size()).clear();

            return result;
        }
    }
}