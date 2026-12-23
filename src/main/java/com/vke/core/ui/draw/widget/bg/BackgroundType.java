package com.vke.core.ui.draw.widget.bg;

import java.util.function.Supplier;

public record BackgroundType(Supplier<Background> factory) {
    public static final BackgroundType NULL_TYPE = new BackgroundType(() -> null);
}
