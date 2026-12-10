package com.vke.api.window;

import com.vke.api.event2.Event;

public class WindowResizeEvent implements Event {
    public final Window window;
    public final int width, height;

    public WindowResizeEvent(Window window, int width, int height) {
        this.window = window;
        this.width = width;
        this.height = height;
    }
}
