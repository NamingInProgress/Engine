package com.vke.core.window2;

import com.vke.api.event.EventBus;
import com.vke.api.window2.CursorState;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.core.Context;
import com.vke.core.services2.Services;
import com.vke.utils.exception.Unreachable;
import org.joml.Vector2i;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWVidMode;
import org.lwjgl.system.MemoryUtil;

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
        GLFW.glfwGetWindowPos(primaryMonitor, x, y);

        int[] pWidth = new int[1];
        int[] pHeight = new int[1];
        GLFW.glfwGetWindowSize(handle, pWidth, pHeight);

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

    }

    @Override
    public void show() {
        if (!bus.fire(new WindowEvents.WindowShowEvent(this, id))) return;
        GLFW.glfwShowWindow(handle);
    }

    @Override
    public void requestClose() {
        GLFW.glfwSetWindowShouldClose(handle, true);
    }

    @Override
    public void cleanUp() {
        GLFW.glfwDestroyWindow(handle);
    }

    @Override
    public CursorState getCursorState() {
        return cursor;
    }

    @Override
    public void setCursorState(CursorState state) {
        if (!bus.fire(new WindowEvents.CursorStateChangeEvent(this, id, this.cursor, state))) return;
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

        if (!bus.fire(new WindowEvents.WindowStateChangeEvent(this, id, this.state, state))) return;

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
        if (!bus.fire(new WindowEvents.WindowSetSizeEvent(this, id, w, h, width, height))) return;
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
        if (!bus.fire(new WindowEvents.WindowSetPositionEvent(this, id, this.x, this.y, x, y))) return;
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
        if (!bus.fire(new WindowEvents.WindowSetTitleEvent(this, id, this.title, title))) return;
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
