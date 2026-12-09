package com.vke.core.window2;

import com.vke.api.event.CancellableEvent;
import com.vke.api.event.Event;
import com.vke.api.window2.CursorState;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;

public class WindowEvents {

    public static final class WindowCreateEvent extends Event {
        public final Window window;
        public final Window.WindowId id;
        public final WindowConfig config;

        public WindowCreateEvent(Window window, Window.WindowId id, WindowConfig config) {
            this.window = window;
            this.id = id;
            this.config = config;
        }
    }

    public static final class WindowCloseEvent extends WindowEvent {
        public WindowCloseEvent(Window window, Window.WindowId id) {
            super(window, id);
        }
    }

    public static final class WindowShowEvent extends WindowEvent {
        public WindowShowEvent(Window window, Window.WindowId id) {
            super(window, id);
        }
    }

    public static final class CursorStateChangeEvent extends WindowEvent {
        public final CursorState oldState, newState;

        public CursorStateChangeEvent(Window window, Window.WindowId id, CursorState oldState, CursorState newState) {
            super(window, id);
            this.oldState = oldState;
            this.newState = newState;
        }
    }

    public static final class WindowStateChangeEvent extends WindowEvent {
        public final Window.OpenWindowState oldState, newState;

        public WindowStateChangeEvent(Window window, Window.WindowId id, Window.OpenWindowState oldState, Window.OpenWindowState newState) {
            super(window, id);
            this.oldState = oldState;
            this.newState = newState;
        }
    }

    public static final class WindowSetSizeEvent extends WindowEvent {
        public final int oldWidth, oldHeight, width, height;

        public WindowSetSizeEvent(Window window, Window.WindowId id, int oldWidth, int oldHeight, int width, int height) {
            super(window, id);
            this.oldWidth = oldWidth;
            this.oldHeight = oldHeight;
            this.width = width;
            this.height = height;
        }
    }

    public static final class WindowSetPositionEvent extends WindowEvent {
        public final int oldX, oldY, x, y;

        public WindowSetPositionEvent(Window window, Window.WindowId id, int oldX, int oldY, int x, int y) {
            super(window, id);
            this.oldX = oldX;
            this.oldY = oldY;
            this.x = x;
            this.y = y;
        }
    }

    public static final class WindowSetTitleEvent extends WindowEvent {
        public final CharSequence oldTitle, title;

        public WindowSetTitleEvent(Window window, Window.WindowId id, CharSequence oldTitle, CharSequence title) {
            super(window, id);
            this.oldTitle = oldTitle;
            this.title = title;
        }
    }

    private static class WindowEvent extends CancellableEvent {
        public final Window window;
        public final Window.WindowId id;

        public WindowEvent(Window window, Window.WindowId id) {
            this.window = window;
            this.id = id;
        }
    }

}
