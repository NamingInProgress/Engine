package com.vke.core.ui.geometry;

import com.vke.api.rendering.abstraction.renderer.data.RenderingEncoder;

public record Clip(float w, float h, float tlX, float tlY, float trX, float trY, float brX, float brY, float blX, float blY) {
    @SuppressWarnings("all fuck you intellij")
    public void putSelf(RenderingEncoder enc) {
        enc.float4(tlX, trX, brX, blX);
        enc.float4(tlY, trY, brY, blY);
        enc.float2(w, h);
    }
}
