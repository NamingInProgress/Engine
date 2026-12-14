package com.vke.core.ui.geometry;

public record Rect(float x, float y, float w, float h) {
    public Rect(float a, float b, float c, float d, boolean isX1Y1X2Y2) {
        this(a, b, isX1Y1X2Y2 ? c - a : c, isX1Y1X2Y2 ? d - b : d);
    }
}
