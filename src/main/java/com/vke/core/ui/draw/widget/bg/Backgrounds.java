package com.vke.core.ui.draw.widget.bg;

public final class Backgrounds {
    public static final BackgroundType SOLID = new BackgroundType(SolidBackground::new);
    public static final BackgroundType GRADIENT = new BackgroundType(GradientBackground::new);

    private Backgrounds() {}
}
