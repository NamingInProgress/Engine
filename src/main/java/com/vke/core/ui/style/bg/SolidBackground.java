package com.vke.core.ui.style.bg;

import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.api.rendering.abstraction.renderer.pipeline.RenderPipeline;
import com.vke.api.rendering.abstraction.renderer.pipeline.resource.buf.ValueResource;
import com.vke.core.color.Color;
import com.vke.core.color.RgbColor;
import com.vke.core.ui.draw.DrawCtx;
import com.vke.core.ui.geometry.Clip;

import java.io.IOException;

public class SolidBackground extends InstancedRectBackground{
    private static final BackgroundKey KEY = new BackgroundKey(SolidBackground.class);

    private static ValueResource colorRes, resolutionRes;

    private RgbColor color;

    public SolidBackground(Color color) {
        super("vke:pipelines/bg/solid.pipeline.xml");
        this.color = color.toRgb();
    }

    public RgbColor getColor() {
        return color;
    }

    public void setColor(Color color) {
        this.color = color.toRgb();
    }

    @Override
    public void init(RenderSystem system) throws IOException {
        super.init(system);

        RenderPipeline pl = pipeline.assume(system);
        colorRes = pl.resource("color");
        resolutionRes = pl.resource("resolution");
    }

    @Override
    public boolean isInit() {
        return colorRes != null;
    }

    @Override
    public void draw(DrawCtx draw, Clip[] clips, int length) {
        Texture tex = draw.target();
        colorRes.write(color::putSelf);
        resolutionRes.write(slice -> slice.float2(tex.width(), tex.height()));

        super.draw(draw, clips, length);

        CommandBuffer cmd = draw.cmd();
        cmd.drawIndexed(INDICES.length, length, 0, 0, 0);
        cmd.endRendering();
    }

    @Override
    public BackgroundKey getKey() {
        return KEY;
    }

    @Override
    protected boolean usesPushConstants() {
        return true;
    }
}
