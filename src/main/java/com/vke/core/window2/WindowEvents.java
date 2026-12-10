package com.vke.core.window2;

import com.vke.api.event2.CancellableEvent;
import com.vke.api.event2.Event;
import com.vke.api.event2.RecyclableEvent;
import com.vke.api.window2.Action;
import com.vke.api.window2.CursorState;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.core.input.keyboard.Key;
import com.vke.core.input.mouse.Button;

public class WindowEvents {
    // region Lifecycle
    public record WindowCreateEvent(Window window, WindowConfig config) implements Event { }

    public static final class WindowCloseEvent extends WindowEvent {
        public WindowCloseEvent(Window window) {
            super(window);
        }
    }
    // endregion

    // region Window Set Events
    public record WindowFocusEvent(Window window, boolean focused) implements Event { }

    public static final class WindowShowEvent extends WindowEvent {
        public WindowShowEvent(Window window) {
            super(window);
        }
    }

    public static final class CursorStateChangeEvent extends WindowEvent {
        public final CursorState oldState, newState;

        public CursorStateChangeEvent(Window window, CursorState oldState, CursorState newState) {
            super(window);
            this.oldState = oldState;
            this.newState = newState;
        }
    }

    public static final class WindowStateChangeEvent extends WindowEvent {
        public final Window.OpenWindowState oldState, newState;

        public WindowStateChangeEvent(Window window, Window.OpenWindowState oldState, Window.OpenWindowState newState) {
            super(window);
            this.oldState = oldState;
            this.newState = newState;
        }
    }

    public static final class WindowSetSizeEvent extends WindowEvent {
        public final int oldWidth, oldHeight, width, height;

        public WindowSetSizeEvent(Window window, int oldWidth, int oldHeight, int width, int height) {
            super(window);
            this.oldWidth = oldWidth;
            this.oldHeight = oldHeight;
            this.width = width;
            this.height = height;
        }
    }

    public static final class WindowSetPositionEvent extends WindowEvent {
        public final int oldX, oldY, x, y;

        public WindowSetPositionEvent(Window window, int oldX, int oldY, int x, int y) {
            super(window);
            this.oldX = oldX;
            this.oldY = oldY;
            this.x = x;
            this.y = y;
        }
    }

    public static final class WindowSetTitleEvent extends WindowEvent {
        public final CharSequence oldTitle, title;

        public WindowSetTitleEvent(Window window, CharSequence oldTitle, CharSequence title) {
            super(window);
            this.oldTitle = oldTitle;
            this.title = title;
        }
    }

    private static abstract class WindowEvent extends CancellableEvent {
        public final Window window;
        public final Window.WindowId id;

        public WindowEvent(Window window) {
            this.window = window;
            this.id = window.id();
        }
    }
    // endregion

    // region Window Events
    public record WindowShownEvent(Window window) implements Event {}
    public record WindowResizedEvent(Window window, int oldWidth, int oldHeight, int width, int height) implements Event {}
    public record FramebufferResizedEvent(Window window, int oldWidth, int oldHeight, int width, int height) implements Event {}
    public record WindowMovedEvent(Window window, int oldX, int oldY, int x, int y) implements Event {}
    public record WindowStateChangedEvent(Window window, Window.OpenWindowState oldState, Window.OpenWindowState newState) implements Event {}
    // endregion

    // region Input
    // region Keyboard
    public static final class WindowKeyEvent implements RecyclableEvent {
        public Window window;
        public Key key;
        public Action action;
        public int scan, mods;

        @Override
        public void apply(Object... args) {
            window = (Window) args[0];
            key = (Key) args[1];
            action = (Action) args[2];
            scan = (int) args[3];
            mods = (int) args[4];
        }
    }

    public static final class WindowCharEvent implements RecyclableEvent {
        public Window window;
        public int codepointUTF32;

        @Override
        public void apply(Object... args) {
            window = (Window) args[0];
            codepointUTF32 = (int) args[1];
        }
    }
    // endregion

    // region Mouse
    public static final class WindowMouseMoveEvent implements RecyclableEvent {
        public Window window;
        public double x, y;

        @Override
        public void apply(Object... args) {
            window = (Window) args[0];
            x = (double) args[1];
            y = (double) args[2];
        }
    }

    public static final class WindowMouseClickedEvent implements RecyclableEvent {
        public Window window;
        public Button button;
        public Action action;
        public int mods;

        @Override
        public void apply(Object... args) {
            window = (Window) args[0];
            button = (Button) args[1];
            action = (Action) args[2];
            mods = (int) args[3];
        }
    }

    public static final class WindowMouseScrollEvent implements RecyclableEvent {
        public Window window;
        public double dx, dy;

        @Override
        public void apply(Object... args) {
            window = (Window) args[0];
            dx = (double) args[1];
            dy = (double) args[2];
        }
    }
    // endregion
    // endregion
}
