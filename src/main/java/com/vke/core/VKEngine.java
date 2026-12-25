package com.vke.core;

import com.vke.api.app.App;
import com.vke.api.app.Version;
import com.vke.api.event2.EventBus;
//import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.api.rendering2.renderer.swapchain.VSyncMode;
import com.vke.api.rendering2.service.Renderer;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.core.framable.service.FramableManager;
import com.vke.core.mesh.MeshPrefab;
import com.vke.api.logger.Logger;
import com.vke.api.registry.VKERegistrate;
import com.vke.api.registry.VKERegistries;
import com.vke.core.event.events.lifetime.AppLifecycleEvents;
import com.vke.core.logger.SOUT;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.profiler.AppTimer;
import com.vke.core.profiler.service.Profiler;
import com.vke.core.rendering2.target.service.RenderTargetManager;
import com.vke.core.services2.ServiceManager;
import com.vke.core.profiler.DummyProfilerImpl;
import com.vke.core.services2.Services;
import com.vke.api.app.Namespace;
import com.vke.core.window2.service.WindowManager;
import com.vke.impl.event.EngineLifecycleEvents;
import com.vke.utils.iter.Iter;
import org.lwjgl.glfw.GLFW;

import java.util.*;

import static org.lwjgl.glfw.GLFW.glfwPollEvents;

public class VKEngine extends Context {
    public static final String VKE_NAMESPACE = "vke";
    public static final VKERegistrate REGISTRATE = VKERegistries.get(VKE_NAMESPACE);

    public static Profiler PROFILER;

    private final Logger soutLogger;

    private final EngineCreateInfo createInfo;
    private final ServiceManager serviceManager;

    private App app;

    private final FramableManager framableManager;
    private final WindowManager windowManager;
    private Renderer renderer;
    private Window window;
    private EventBus bus;

    private final List<String> namespaces;

    private final Map<String, Object> properties = new HashMap<>();
    private final Set<String> blockedProperties = new HashSet<>();

    public VKEngine(EngineCreateInfo createInfo) {
        super(Namespace.of(VKE_NAMESPACE));

        if (!createInfo.releaseMode) System.out.println("Process Handle: " + ProcessHandle.current().pid());

        this.createInfo = createInfo;
        this.namespaces = new ArrayList<>() {{ add(VKE_NAMESPACE);
            if (!getAppNamespace().equals(VKE_NAMESPACE)) add(getAppNamespace());
        }};
        this.soutLogger = LoggerFactory.get(SOUT.TAG);

        this.serviceManager = new ServiceManager(this);
        Services.init(serviceManager, this);
        bus = service(Services.EVENT_BUS);

        SOUT.redirect(soutLogger);

        PROFILER = new DummyProfilerImpl();

        framableManager = service(Services.FRAMABLE_MANAGER);
        windowManager = service(Services.WINDOW_MANAGER);

        bus.fire(new EngineLifecycleEvents.EngineReadyEvent());

        registerSerializers();
    }

    public void start(App app) {
        bus.fire(new EngineLifecycleEvents.PropertiesReadyEvent());

        framableManager.registerFramable(app);

//        this.window = windowManager.createWindow(new WindowConfig("BEAR test!"));

        this.app = app;
        AppLifecycleEvents.PreLoad event = new AppLifecycleEvents.PreLoad(app);
        bus.fire(event);
        this.namespaces.addAll(event.getPlugins());

        app.onInit(this);
        bus.fire(new AppLifecycleEvents.PostLoad(app));

        //needs some basic intitialization done like window and assets
        renderer = service(Services.RENDERER);

        RenderTargetManager rtm = service(Services.RENDER_TARGET_MANAGER);
        var target = rtm.createWindowTarget(WindowConfig.defaults(), VSyncMode.Off);
        target.setEnabled(true);
        this.window = windowManager.getWindow(target.windowId());
        this.window.show();

        while (!GLFW.glfwWindowShouldClose(window.id().value())) {
            if (window.getOpenState() != Window.OpenWindowState.Minimized) {
                framableManager.handlePossibleFrame();
            }

            glfwPollEvents();
        }

//        renderer.beforeTerminate();
        free();
    }

    private void free() {
        bus.fire(new AppLifecycleEvents.PreFree(app));
        app.free();
        bus.fire(new AppLifecycleEvents.PostFree(app));

        bus.fire(new EngineLifecycleEvents.EngineCloseEvent());

        window.requestClose();
        serviceManager.free();
    }

    public Window getWindow() {
        return this.window;
    }

    public App getApp() {
        return app;
    }

    public Version getAppVersion() {
        return createInfo.applicationVersion;
    }

    public Identifier idForLocale(Locale locale) {
        return id(locale.getLanguage());
    }
    public String getAppNamespace() {
        return createInfo.applicationNamespace;
    }

    public boolean isDebugMode() { return !this.createInfo.releaseMode; }

    public Iter<String> getAllNamespacesStr() {
        return Iter.of(namespaces);
    }

    public Iter<Namespace> getAllNamespaces() {
        return getAllNamespacesStr().map(Namespace::of);
    }// brb gonna uh do stuff so i dont have to leave room later :thumbsup:

    public ServiceManager getServiceManager() { return this.serviceManager; }

    @Override
    public VKEngine getEngine() {
        return this;
    }

    public Context createNewContext(String namespace) {
        return new ModuleContext(Namespace.of(namespace), this);
    }

    @Override
    public void setProperty(String name, Object value) {
        if (blockedProperties.contains(name)) throw new IllegalStateException("Property %s has been blocked from changing".formatted(name));
        properties.put(name, value);
    }

    @Override
    public <T> T getProperty(String name) {
        return (T) properties.get(name);
    }

    public void blockProperty(String name) {
        blockedProperties.add(name);
    }

    private void registerSerializers() {
        MeshPrefab.registerSerializers();
        Identifier.registerSerializers();
        FileIdentifier.registerSerializers();
    }

    public EngineCreateInfo getCreateInfo() {
        return createInfo;
    }

    public void explode() {
        throwException(new RuntimeException("boom!"), "java code");
    }
}
