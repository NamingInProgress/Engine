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
import org.lwjgl.glfw.*;
import org.lwjgl.system.MemoryUtil;

public class GlfwWindow implements Window {
    private static final String HERE = "GlfwWindow";

    private final WindowId id;

    private final long handle;

    private OpenWindowState state = OpenWindowState.Normal;
    private CursorState cursor = CursorState.Normal;
    private int x, y, w, h;
    private int fw, fh;
    private int px, py, pw, ph;
    private CharSequence title;
    private boolean resizable, decorated;

    private final EventBus bus;

    private boolean shown;

    public GlfwWindow(Context ctx, long handle, WindowId id, WindowConfig conf) {
        this.handle = handle;
        this.id = id;
        this.title = conf.title();
        this.bus = ctx.service(Services.EVENT_BUS);

        this.resizable = conf.resizable();
        this.decorated = conf.decorated();

        setupCallbacks();

        long primaryMonitor = GLFW.glfwGetPrimaryMonitor();
        GLFWVidMode vidMode = GLFW.glfwGetVideoMode(primaryMonitor);

        if (vidMode == null) {
            ctx.throwException(new IllegalStateException("Failed to get Video Mode for primary monitor"), HERE);
            throw new Unreachable();
        }

        int[] pWidth = new int[1];
        int[] pHeight = new int[1];
        GLFW.glfwGetWindowSize(handle, pWidth, pHeight);

        int[] monitorX = new int[1];
        int[] monitorY = new int[1];
        GLFW.glfwGetMonitorPos(primaryMonitor, monitorX, monitorY);

        int[] wx = new int[1], wy = new int[1];
        GLFW.glfwGetWindowPos(handle, wx, wy);
        x = wx[0]; y = wy[0];

        int cx = monitorX[0] + (vidMode.width()  - pWidth[0]) / 2;
        int cy = monitorY[0] + (vidMode.height() - pHeight[0]) / 2;
        if (requestPosition(cx, cy)) {
            x = cx; y = cy;
        }

        w = pWidth[0];
        h = pHeight[0];

        GLFW.glfwGetFramebufferSize(handle, pWidth, pHeight);
        fw = pWidth[0];
        fh = pHeight[0];

        state = currentGlfwState();

        if (conf.autoShow()) this.show();
    }

    private void setupCallbacks() {
        GLFW.glfwSetWindowFocusCallback(handle, (_, focused) ->
            bus.fire(new WindowEvents.WindowFocusEvent(GlfwWindow.this, focused))
        );
        GLFW.glfwSetWindowPosCallback(handle, (_, nx, ny) -> {
            int ox = x, oy = y; x = nx; y = ny;
            bus.fire(new WindowEvents.WindowMovedEvent(this, ox, oy, nx, ny));
        });
        GLFW.glfwSetWindowSizeCallback(handle, (_, nw, nh) -> {
            int ow = w, oh = h; w = nw; h = nh;
            bus.fire(new WindowEvents.WindowResizedEvent(this, ow, oh, nw, nh));
        });
        GLFW.glfwSetFramebufferSizeCallback(handle, (_, nw, nh) -> {
            int ow = fw, oh = fh; fw = nw; fh = nh;
            bus.fire(new WindowEvents.FramebufferResizedEvent(this, ow, oh, nw, nh));
        });
        GLFW.glfwSetWindowIconifyCallback(handle, (_, iconified) -> {
            updateState(iconified ? OpenWindowState.Minimized : currentGlfwState());
        });
        GLFW.glfwSetWindowMaximizeCallback(handle, (_, _) -> {
            updateState(currentGlfwState());
        });

        GLFW.glfwSetKeyCallback(handle, (_, keyCode, scanCode, action, mods) -> {
            bus.fire(WindowEvents.WindowKeyEvent.class,
                    GlfwWindow.this,
                    Key.fromGlfw(keyCode),
                    GlfwUtils.actionFromInt(action),
                    scanCode,
                    mods);
        });
        GLFW.glfwSetCharCallback(handle, (_, codepoint) -> {
            bus.fire(WindowEvents.WindowCharEvent.class,
                    GlfwWindow.this,
                    codepoint);
        });

        GLFW.glfwSetCursorPosCallback(handle, (_, x, y) -> {
            bus.fire(WindowEvents.WindowMouseMoveEvent.class,
                    GlfwWindow.this,
                    x,
                    y);
        });
        GLFW.glfwSetMouseButtonCallback(handle, (_, button, action, mods) -> {
            bus.fire(WindowEvents.WindowMouseClickedEvent.class,
                    GlfwWindow.this,
                    Button.fromGlfw(button),
                    GlfwUtils.actionFromInt(action),
                    mods);
        });
        GLFW.glfwSetScrollCallback(handle, (_, dx, dy) -> {
            bus.fire(WindowEvents.WindowMouseScrollEvent.class,
                    GlfwWindow.this,
                    dx,
                    dy);
        });
    }

    private OpenWindowState currentGlfwState() {
        if (GLFW.glfwGetWindowMonitor(handle) != MemoryUtil.NULL)                    return OpenWindowState.Fullscreen;
        if (GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_ICONIFIED) == GLFW.GLFW_TRUE) return OpenWindowState.Minimized;
        if (GLFW.glfwGetWindowAttrib(handle, GLFW.GLFW_MAXIMIZED) == GLFW.GLFW_TRUE) return OpenWindowState.Maximized;
        return OpenWindowState.Normal;
    }

    /** The only place `state` changes. */
    private void updateState(OpenWindowState newState) {
        if (newState == state) return;
        OpenWindowState old = state;
        state = newState;
        bus.fire(new WindowEvents.WindowStateChangedEvent(this, old, newState));
    }

    @Override
    public void show() {
        if (bus.fire(new WindowEvents.WindowShowEvent(this))) return;
        GLFW.glfwShowWindow(handle);
        this.shown = true;
        bus.fire(new WindowEvents.WindowShownEvent(this));
    }

    @Override
    public void requestClose() {
        GLFW.glfwSetWindowShouldClose(handle, true);
    }

    @Override
    public void cleanUp() {
        Callbacks.glfwFreeCallbacks(handle);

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
        updateState(state);
    }

    @Override
    public boolean canRender() {
        return this.shown && state != OpenWindowState.Minimized;
    }

    @Override
    public int getFbWidth() {
        return fw;
    }

    @Override
    public int getFbHeight() {
        return fh;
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

    private boolean requestPosition(int nx, int ny) {
        if (bus.fire(new WindowEvents.WindowSetPositionEvent(this, x, y, nx, ny))) return false;
        GLFW.glfwSetWindowPos(handle, nx, ny);
        return true;
    }

    @Override
    public void setPosition(int x, int y) {
        requestPosition(x, y);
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
    public void setResizable(boolean resizable) {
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

    public long getHandle() { return this.handle; }
}
