package com.vke.core.ui.geometry;

import com.vke.api.rendering.abstraction.renderer.data.RenderingEncoder;

public final class Clip {
    public float x;
    public float y;
    public float w;
    public float h;
    public float tlX;
    public float tlY;
    public float trX;
    public float trY;
    public float brX;
    public float brY;
    public float blX;
    public float blY;
    public int z;

    public Clip(float x, float y, float w, float h, float tlX, float tlY, float trX, float trY, float brX, float brY, float blX, float blY, int z) {
        this.x = x;
        this.y = y;
        this.w = w;
        this.h = h;
        this.tlX = tlX;
        this.tlY = tlY;
        this.trX = trX;
        this.trY = trY;
        this.brX = brX;
        this.brY = brY;
        this.blX = blX;
        this.blY = blY;
        this.z = z;
    }

    public Clip() {
    }

    @SuppressWarnings("all fuck you intellij")
    public void putSelf(RenderingEncoder enc) {
        enc.float4(tlX, trX, brX, blX);
        enc.float4(tlY, trY, brY, blY);
        enc.float4(x, y, w, h);
        enc.int1(z);
    }

    public static Clip sameCirlce(float x, float y, float w, float h, float rad, int z) {
        return new Clip(x, y, w, h, rad, rad, rad, rad, rad, rad, rad, rad, z);
    }
}
