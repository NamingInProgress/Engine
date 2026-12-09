package com.vke.core.window2.service;

import com.vke.api.event.EventBus;
import com.vke.api.event.EventListener;
import com.vke.api.event.SubscribeEvent;
import com.vke.api.logger.LogLevel;
import com.vke.api.logger.Logger;
import com.vke.api.services2.ServiceImpl;
import com.vke.api.utils.OSType;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.core.VKEngine;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.services2.Services;
import com.vke.core.window2.GlfwWindow;
import com.vke.core.window2.WindowEvents;
import com.vke.utils.Utils;
import com.vke.utils.iter.Iter;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.system.MemoryUtil;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;

public class GlfwWindowManager extends ServiceImpl implements WindowManager, EventListener {

    private static final String HERE = "GlfwWindowManager";
    public static Logger LOGGER;

    private final HashMap<Window.WindowId, Window> windows = new HashMap<>();
    private final HashSet<Window.WindowId> visibleWindows = new HashSet<>();

    private final EventBus bus;

    public GlfwWindowManager(VKEngine engine) {
        super(Services.WINDOW_MANAGER, engine);
        this.bus = engine.service(Services.EVENT_BUS);

        LOGGER = LoggerFactory.get("Glfw Window Manager");
        String s = engine.getProperty("vke:wm-silent-logger");
        if (!engine.hasProperty("vke:wm-silent-logger")) {
            LOGGER.minimumLogLevel(LogLevel.TRACE);
        } else {
            LOGGER.minimumLogLevel(LogLevel.DEBUG);
        }

        bus.register(this);
    }

    @Override
    protected void onInitialize() {
        LOGGER.info("Initializing GLFW Window Manager");

        if (Utils.getOSType() == OSType.LINUX) {
            GLFW.glfwInitHint(GLFW.GLFW_PLATFORM, GLFW.GLFW_PLATFORM_X11);
            LOGGER.info("OS Type is LINUX, switching to X11.");
        }

        GLFW.glfwSetErrorCallback((err, desc) -> {
            LOGGER.error("GLFW Window Manager received error (%d): %s", err, GLFWErrorCallback.getDescription(desc));
        });

        if (!GLFW.glfwInit()) {
            engine.throwException(new IllegalStateException("Failed to initialize GLFW"), HERE);
        }
    }

    @SubscribeEvent
    public void onWindowShow(WindowEvents.WindowShowEvent event) {
        visibleWindows.add(event.id);
    }

    @SubscribeEvent
    public void onWindowStateChange(WindowEvents.WindowStateChangeEvent event) {
        if (event.newState == Window.OpenWindowState.Minimized) {
            visibleWindows.remove(event.id);
        } else {
            visibleWindows.add(event.id);
        }
    }

    @Override
    public synchronized Window createWindow(WindowConfig config) {
        GLFW.glfwDefaultWindowHints();
        GLFW.glfwWindowHint(GLFW.GLFW_CLIENT_API, GLFW.GLFW_NO_API);

        GLFW.glfwWindowHint(GLFW.GLFW_RESIZABLE, config.isResizable());
        GLFW.glfwWindowHint(GLFW.GLFW_VISIBLE, config.isVisible());
        GLFW.glfwWindowHint(GLFW.GLFW_DECORATED, config.isDecorated());
        GLFW.glfwWindowHint(GLFW.GLFW_FLOATING, config.isFloating());
        GLFW.glfwWindowHint(GLFW.GLFW_MAXIMIZED, config.isMaximized());

        long handle = GLFW.glfwCreateWindow(config.width(), config.height(), config.title(),
                MemoryUtil.NULL, MemoryUtil.NULL); // TODO: Figure out primary monitors and other stuffs

        if (handle == MemoryUtil.NULL) {
            engine.throwException(new IllegalStateException("Failed to create window. Window config: " + config), HERE);
        }

        Window.WindowId id = new Window.WindowId(handle);

        GlfwWindow window = new GlfwWindow(engine, handle, id, config);
        windows.put(id, window);

        LOGGER.trace("Created new GLFW Window with id %d", id.value());

        bus.fire(new WindowEvents.WindowCreateEvent(window, id, config));

        return window;
    }

    @Override
    public synchronized void destroyWindow(Window.WindowId id) {
        Window w = windows.get(id);

        if (w != null) {
            boolean alive = bus.fire(new WindowEvents.WindowCloseEvent(w, id));

            if (!alive) {
                LOGGER.trace("Cancelled the window close event for id: " + id);
                return;
            }

            windows.remove(id);
            w.requestClose();

            LOGGER.trace("Closed window with id %d", id.value());
        } else {
            engine.throwException(new IllegalArgumentException("Window (ID: " + id.value() + ") can not be destroyed, as it was not registered."), HERE);
        }
    }

    public HashSet<Window.WindowId> getVisibleWindows() {
        return visibleWindows;
    }

    @Override
    public synchronized Window getWindow(Window.WindowId id) {
        return windows.get(id);
    }

    @Override
    public synchronized Iter<Window> getWindows() {
        return Iter.of(windows.values());
    }

    @Override
    public List<String> dependencies() {
        return List.of(Services.EVENT_BUS);
    }

    @Override
    public void free() {
        for (Window w : windows.values()) {
            w.requestClose();
        }

        GLFW.glfwTerminate();
    }
}
