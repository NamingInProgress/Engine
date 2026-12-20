package com.vke.core.ui.style.bg;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.data.RenderingEncoder;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.api.rendering.abstraction.renderer.pipeline.Pipeline;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.buf.FieldArrayResource;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.buf.ValueResource;
import com.vke.core.color.RgbColor;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.geometry.Clip;

import java.io.IOException;
import java.util.List;

public class GradientBackground extends InstancedRectBackground {
    private static final BackgroundKey KEY = new BackgroundKey(GradientBackground.class);

    private static ValueResource nStopsRes, resulutionRes, fromRes, toRes, angleRes;
    private static FieldArrayResource stopsRes;

    private RgbColor from, to;
    private List<ColorStop> colorStops;
    private float angle;

    public GradientBackground(RgbColor from, RgbColor to, List<ColorStop> colorStops, float angle) {
        super("vke:pipelines/bg/gradient.pipeline.xml");

        this.from = from;
        this.to = to;
        this.colorStops = colorStops;
        this.angle = angle;
    }

    public RgbColor getFrom() {
        return from;
    }

    public void setFrom(RgbColor from) {
        this.from = from;
    }

    public RgbColor getTo() {
        return to;
    }

    public void setTo(RgbColor to) {
        this.to = to;
    }

    public List<ColorStop> getColorStops() {
        return colorStops;
    }

    public void setColorStops(List<ColorStop> colorStops) {
        this.colorStops = colorStops;
    }

    public float getAngle() {
        return angle;
    }

    public void setAngle(float angle) {
        this.angle = angle;
    }

    @Override
    public void init(RenderSystem system) throws IOException {
        super.init(system);

        Pipeline pl = pipeline.assume(system);
        nStopsRes = pl.resource("nStops");
        resulutionRes = pl.resource("resolution");
        fromRes = pl.resource("from");
        toRes = pl.resource("to");
        angleRes = pl.resource("angle");

        stopsRes = pl.resource("u_GradientBuffer.stops");
    }

    @Override
    public boolean isInit() {
        return nStopsRes != null;
    }

    @Override
    public void draw(DrawCtx draw, Clip[] clips, int length) {
        Texture tex = draw.target();
        nStopsRes.write(slice -> slice.int1(colorStops.size()));
        resulutionRes.write(slice -> slice.float2(tex.width(), tex.height()));
        fromRes.write(from::putSelf);
        toRes.write(to::putSelf);
        angleRes.write(slice -> slice.float1(angle));

        super.draw(draw, clips, length);

        for (int i = 0; i < colorStops.size(); i++) {
            ColorStop colorStop = colorStops.get(i);
            stopsRes.write(i, colorStop::putSelf);
        }

        CommandBuffer cmd = draw.cmd();
        cmd.drawIndexed(INDICES.length, length, 0, 0, 0);
        cmd.endRendering();
    }

    @Override
    public BackgroundKey getKey() {
        return KEY;
    }

    public record ColorStop(float pos, RgbColor color) {
        public void putSelf(RenderingEncoder enc) {
            color.putSelf(enc);
            enc.float1(pos);
        }
    }

    @Override
    protected boolean usesPushConstants() {
        return true;
    }
}
