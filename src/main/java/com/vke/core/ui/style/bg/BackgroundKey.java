package com.vke.core.ui.style.bg;

public record BackgroundKey(Class<? extends Background> clazz) {
    public static final BackgroundKey NULL_KEY = new BackgroundKey(Background.class);
}
