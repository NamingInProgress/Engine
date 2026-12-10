package com.vke.core.window2;

import com.vke.api.event2.EventBus;
import com.vke.api.window2.CursorState;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.core.Context;
import com.vke.core.input.keyboard.Key;
import com.vke.core.input.mouse.Button;
import com.vke.core.services2.Services;
import com.vke.utils.exception.Unreachable;
import org.joml.Vector2i;
import org.lwjgl.glfw.*;
import org.lwjgl.system.MemoryUtil;

import static org.lwjgl.glfw.GLFW.*;

public class GlfwWindow implements Window {
    private static final String HERE = "GlfwWindow";

    private final WindowId id;

    private final long handle;

    private OpenWindowState state = OpenWindowState.Normal;
    private CursorState cursor = CursorState.Normal;
    private int x, y, w, h;
    private int px, py, pw, ph;
    private CharSequence title;
    private boolean resizable, decorated;

    // Callbacks
    private GLFWWindowFocusCallback focusCallback;
    private GLFWWindowPosCallback windowPosCallback;
    private GLFWFramebufferSizeCallback framebufferSizeCallback;
    private GLFWWindowIconifyCallback iconifyCallback;
    private GLFWWindowMaximizeCallback windowMaximizeCallback;

    private GLFWKeyCallback keyCallback;
    private GLFWCharCallback charCallback;

    private GLFWCursorPosCallback cursorPosCallback;
    private GLFWMouseButtonCallback mouseButtonCallback;
    private GLFWScrollCallback scrollCallback;

    private final EventBus bus;

    public GlfwWindow(Context ctx, long handle, WindowId id, WindowConfig conf) {
        this.handle = handle;
        this.id = id;
        this.title = conf.title();
        this.bus = ctx.service(Services.EVENT_BUS);

        long primaryMonitor = GLFW.glfwGetPrimaryMonitor();
        GLFWVidMode vidMode = GLFW.glfwGetVideoMode(primaryMonitor);

        if (vidMode == null) {
            ctx.throwException(new IllegalStateException("Failed to get Video Mode for primary monitor"), HERE);
            throw new Unreachable();
        }

        setupCallbacks();

        int[] x = new int[1]; int[] y = new int[1];
        GLFW.glfwGetWindowPos(handle, x, y);

        int[] pWidth = new int[1];
        int[] pHeight = new int[1];
        GLFW.glfwGetWindowSize(handle, pWidth, pHeight);

        w = pWidth[0];
        h = pHeight[0];

        Vector2i position = new Vector2i(
                (vidMode.width() - pWidth[0]) / 2,
                (vidMode.height() - pHeight[0]) / 2
        ).add(x[0], y[0]);

        setPosition(position);

        if (conf.fullscreen()) {
            setOpenState(OpenWindowState.Fullscreen);
        }
    }

    private void setupCallbacks() {
        this.focusCallback = GLFW.glfwSetWindowFocusCallback(handle, (_, focused) ->
            bus.fire(new WindowEvents.WindowFocusEvent(GlfwWindow.this, focused))
        );
        this.windowPosCallback = GLFW.glfwSetWindowPosCallback(handle, (_, xpos, ypos) ->
            setPosition(xpos, ypos)
        );
        this.framebufferSizeCallback = GLFW.glfwSetFramebufferSizeCallback(handle, (_, xsize, ysize) ->
            setSize(xsize, ysize)
        );
        this.iconifyCallback = GLFW.glfwSetWindowIconifyCallback(handle, (_, iconified) -> {
            if (iconified) {
                setOpenState(OpenWindowState.Minimized);
            } else {
                setOpenState(glfwGetWindowAttrib(handle, GLFW.GLFW_MAXIMIZED) == GLFW.GLFW_TRUE
                        ? OpenWindowState.Maximized
                        : OpenWindowState.Normal);
            }
        });
        this.windowMaximizeCallback = glfwSetWindowMaximizeCallback(handle, (_, maximized) -> {
            if (maximized) {
                setOpenState(OpenWindowState.Maximized);
            } else if (getOpenState() != OpenWindowState.Minimized) {
                setOpenState(OpenWindowState.Normal);
            }
        });

        this.keyCallback = GLFW.glfwSetKeyCallback(handle, (_, keyCode, scanCode, action, mods) -> {
            bus.fire(WindowEvents.WindowKeyEvent.class,
                    GlfwWindow.this,
                    Key.fromGlfw(keyCode),
                    GlfwUtils.actionFromInt(action),
                    scanCode,
                    mods);
        });
        this.charCallback = GLFW.glfwSetCharCallback(handle, (_, codepoint) -> {
            bus.fire(WindowEvents.WindowCharEvent.class,
                    GlfwWindow.this,
                    codepoint);
        });

        this.cursorPosCallback = GLFW.glfwSetCursorPosCallback(handle, (_, x, y) -> {
            bus.fire(WindowEvents.WindowMouseMoveEvent.class,
                    GlfwWindow.this,
                    x,
                    y);
        });
        this.mouseButtonCallback = GLFW.glfwSetMouseButtonCallback(handle, (_, button, action, mods) -> {
            bus.fire(WindowEvents.WindowMouseClickedEvent.class,
                    GlfwWindow.this,
                    Button.fromGlfw(button),
                    GlfwUtils.actionFromInt(action),
                    mods);
        });
        this.scrollCallback = GLFW.glfwSetScrollCallback(handle, (_, dx, dy) -> {
            bus.fire(WindowEvents.WindowMouseScrollEvent.class,
                    GlfwWindow.this,
                    dx,
                    dy);
        });
    }

    @Override
    public void show() {
        if (bus.fire(new WindowEvents.WindowShowEvent(this))) return;
        GLFW.glfwShowWindow(handle);
    }

    @Override
    public void requestClose() {
        GLFW.glfwSetWindowShouldClose(handle, true);
    }

    @Override
    public void cleanUp() {
        focusCallback.free();
        windowPosCallback.free();
        framebufferSizeCallback.free();
        iconifyCallback.free();
        windowMaximizeCallback.free();

        keyCallback.free();
        charCallback.free();

        cursorPosCallback.free();
        mouseButtonCallback.free();
        scrollCallback.free();

        GLFW.glfwDestroyWindow(handle);
    }

    @Override
    public CursorState getCursorState() {
        return cursor;
    }

    @Override
    public void setCursorState(CursorState state) {
        if (bus.fire(new WindowEvents.CursorStateChangeEvent(this, this.cursor, state))) return;
        GLFW.glfwSetInputMode(handle, GLFW.GLFW_CURSOR, GlfwUtils.fromCursorState(state));
        this.cursor = state;
    }

    @Override
    public OpenWindowState getOpenState() {
        return state;
    }

    @Override
    public void setOpenState(OpenWindowState state) {
        if (this.state == state) return;

        if (bus.fire(new WindowEvents.WindowStateChangeEvent(this, this.state, state))) return;

        if (this.state == OpenWindowState.Fullscreen) {
            GLFW.glfwSetWindowMonitor(handle, MemoryUtil.NULL, px, py, pw, ph, GLFW.GLFW_DONT_CARE);
        }

        switch (state) {
            case Normal -> GLFW.glfwRestoreWindow(handle);
            case Minimized -> GLFW.glfwIconifyWindow(handle);
            case Maximized -> GLFW.glfwMaximizeWindow(handle);
            case Fullscreen -> {
                long primaryMonitor = GLFW.glfwGetPrimaryMonitor();
                if (primaryMonitor != MemoryUtil.NULL) {
                    GLFWVidMode vidMode = GLFW.glfwGetVideoMode(primaryMonitor);
                    if (vidMode != null) {
                        this.px = x;
                        this.py = y;
                        this.pw = w;
                        this.ph = h;

                        GLFW.glfwSetWindowMonitor(handle, primaryMonitor, 0, 0, vidMode.width(), vidMode.height(), vidMode.refreshRate());
                    }
                }
            }
        }
        this.state = state;
    }

    @Override
    public int getWidth() {
        return w;
    }

    @Override
    public int getHeight() {
        return h;
    }

    /**
     * We do not have to update the internal state Size, because the callback will handle that
     */
    @Override
    public void setSize(int width, int height) {
        if (bus.fire(new WindowEvents.WindowSetSizeEvent(this, w, h, width, height))) return;
        GLFW.glfwSetWindowSize(handle, width, height);
    }

    @Override
    public void setWidth(int width) {
        setSize(width, h);
    }

    @Override
    public void setHeight(int height) {
        setSize(w, height);
    }

    @Override
    public int getX() {
        return x;
    }

    @Override
    public int getY() {
        return y;
    }

    @Override
    public void setPosition(int x, int y) {
        if (bus.fire(new WindowEvents.WindowSetPositionEvent(this, this.x, this.y, x, y))) return;
        GLFW.glfwSetWindowPos(handle, x, y);
    }

    @Override
    public void setX(int x) {
        setPosition(x, y);
    }

    @Override
    public void setY(int y) {
        setPosition(x, y);
    }

    @Override
    public void setTitle(CharSequence title) {
        if (bus.fire(new WindowEvents.WindowSetTitleEvent(this, this.title, title))) return;
        this.title = title;
        GLFW.glfwSetWindowTitle(handle, title);
    }

    @Override
    public CharSequence getTitle() {
        return title;
    }

    @Override
    public void setRezizable(boolean resizable) {
        this.resizable = resizable;
        GLFW.glfwSetWindowAttrib(handle, GLFW.GLFW_RESIZABLE, resizable ? 1 : 0);
    }

    @Override
    public boolean getResizable() {
        return resizable;
    }

    @Override
    public void setDecorated(boolean decorated) {
        this.decorated = decorated;
        GLFW.glfwSetWindowAttrib(handle, GLFW.GLFW_DECORATED, decorated ? 1 : 0);
    }

    @Override
    public boolean getDecorated() {
        return decorated;
    }

    @Override
    public WindowId id() {
        return id;
    }
}
