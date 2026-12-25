package com.vke.core.window2.service;

import com.vke.api.event2.EventBus;
import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.logger.LogLevel;
import com.vke.api.logger.Logger;
import com.vke.api.rendering2.window.WindowRendererBridge;
import com.vke.api.services2.ServiceImpl;
import com.vke.api.utils.OSType;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.core.EngineShutdownPolicy;
import com.vke.core.VKEngine;
import com.vke.core.VkeProperties;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.rendering2.vulkan.VulkanEvents;
import com.vke.core.rendering2.vulkan.VulkanRenderer;
import com.vke.core.rendering2.vulkan.window.GlfwVulkanIntegration;
import com.vke.core.services2.Services;
import com.vke.core.window2.GlfwWindow;
import com.vke.core.window2.WindowEvents;
import com.vke.utils.Utils;
import com.vke.utils.iter.Iter;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWErrorCallback;
import org.lwjgl.glfw.GLFWVulkan;
import org.lwjgl.system.MemoryUtil;

import java.util.*;

public class GlfwWindowManager extends ServiceImpl implements WindowManager, EventListener {

    private static final String HERE = "GlfwWindowManager";
    public static Logger LOGGER = LoggerFactory.get("Glfw Window Manager");

    private final HashMap<Window.WindowId, Window> windows = new HashMap<>();
    private final HashSet<Window.WindowId> visibleWindows = new HashSet<>();
    private final HashMap<String, WindowRendererBridge> bridges = new HashMap<>();
    private Window firstWindow; // This is engine internal only for the exit policy

    private final EventBus bus;

    private EngineShutdownPolicy shutdownPolicy;

    public GlfwWindowManager(VKEngine engine) {
        super(Services.WINDOW_MANAGER, engine);
        this.bus = engine.service(Services.EVENT_BUS);

        bus.register(this);

        this.registerBridge(VulkanRenderer.BACKEND, new GlfwVulkanIntegration());
    }

    @Override
    protected void onInitialize() {
        if (VkeProperties.wmTraceLogger(engine)) {
            LOGGER.minimumLogLevel(LogLevel.TRACE);
        } else {
            LOGGER.minimumLogLevel(LogLevel.DEBUG);
        }

        this.shutdownPolicy = Utils.getPropertyOrDefault(engine, VkeProperties.ENGINE_SHUTDOWN_POLICY, EngineShutdownPolicy.FirstWindowClosed);
        engine.blockProperty(VkeProperties.ENGINE_SHUTDOWN_POLICY);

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
    public void onWindowShown(WindowEvents.WindowShownEvent event) {
        visibleWindows.add(event.window().id());
    } // TODO: Fix

    @SubscribeEvent
    public void onVulkanInstanceCollection(VulkanEvents.InstanceExtensionCollectionEvent e) {
        e.addExtensions(GLFWVulkan.glfwGetRequiredInstanceExtensions());
    }

    @SubscribeEvent
    public void onWindowStateChanged(WindowEvents.WindowStateChangedEvent event) {
        if (event.newState() == Window.OpenWindowState.Minimized) {
            visibleWindows.remove(event.window().id());
        } else {
            visibleWindows.add(event.window().id());
        }
    }

    @Override
    public WindowRendererBridge getBridge(String rendererType) {
        return bridges.get(rendererType);
    }

    @Override
    public void registerBridge(String rendererType, WindowRendererBridge bridge) {
        bridges.put(rendererType, bridge);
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
        if (config.visible()) visibleWindows.add(id);

        LOGGER.trace("Created new GLFW Window with id %d", id.value());

        bus.fire(new WindowEvents.WindowCreateEvent(window, config));

        if (config.fullscreen()) {
            window.setOpenState(Window.OpenWindowState.Fullscreen);
        }

        if (firstWindow == null) firstWindow = window;

        return window;
    }

    @Override
    public synchronized void destroyWindow(Window.WindowId id) {
        Window w = windows.get(id);

        if (w != null) {
            if (bus.fire(new WindowEvents.WindowCloseEvent(w))) {
                LOGGER.trace("Cancelled the window close event for id: " + id);
                return;
            }

            windows.remove(id);
            visibleWindows.remove(id);
            w.requestClose();
            w.cleanUp();

            LOGGER.trace("Closed window with id %d", id.value());
        } else {
            engine.throwException(new IllegalArgumentException("Window (ID: " + id.value() + ") can not be destroyed, as it was not registered."), HERE);
        }
    }

    public Set<Window.WindowId> getVisibleWindows() {
        return Collections.unmodifiableSet(visibleWindows);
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
    public boolean isWindowValid(Window.WindowId id) {
        return windows.containsKey(id);
    }

    @Override
    public boolean shouldClose() {
        if (shutdownPolicy == EngineShutdownPolicy.AllWindowsClosed) {
            return windows.isEmpty();
        } else {
            return isWindowValid(firstWindow.id());
        }
    }

    @Override
    public List<String> dependencies() {
        return List.of(Services.EVENT_BUS);
    }

    @Override
    public void free() {
        for (Window w : windows.values()) {
            w.requestClose();
            w.cleanUp();
        }

        GLFW.glfwTerminate();

        GLFWErrorCallback prev = GLFW.glfwSetErrorCallback(null);
        if (prev != null) prev.free();
    }
}
