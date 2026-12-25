package com.vke.api.window2;

import org.jetbrains.annotations.NotNull;

public record WindowConfig(int width, int height, String title,
                           boolean resizable, boolean visible, boolean decorated,
                           boolean floating, boolean maximized, boolean fullscreen, boolean autoShow) {

    public WindowConfig(String title) {
        this(800, 600, title);
    }

    public WindowConfig(int width, int height, String title) {
        this(width, height, title, true);
    }

    public WindowConfig(int width, int height, String title, boolean resizable) {
        this(width, height, title, resizable, true, true, false, false, false, true);
    }

    public static WindowConfig defaults() {
        return new WindowConfig(800, 600, "VKE");
    }

    public int isResizable() {
        return resizable ? 1 : 0;
    }

    public int isVisible() {
        return visible ? 1 : 0;
    }

    public int isDecorated() {
        return decorated ? 1 : 0;
    }

    public int isFloating() {
        return floating ? 1 : 0;
    }

    public int isFullscreen() {
        return fullscreen ? 1 : 0;
    }

    public int isMaximized() {
        return maximized ? 1 : 0;
    }

    @Override
    public @NotNull String toString() {
        return String.format("W: %d, H: %d, Title: %s, Resizable: %b, Visible: %b, Decorated: %b, Floating: %b, Maximized: %b, Fullscreen: %b, Auto Show: %b",
                width, height, title, resizable, visible, decorated, floating, maximized, fullscreen, autoShow);
    }
}
