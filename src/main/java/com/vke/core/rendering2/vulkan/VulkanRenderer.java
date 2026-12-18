package com.vke.core.rendering2.vulkan;

import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.framable.Framable;
import com.vke.api.logger.LogLevel;
import com.vke.api.logger.Logger;
import com.vke.api.rendering2.renderer.Renderer;
import com.vke.api.rendering2.window.WindowRendererBridge;
import com.vke.api.services2.ServiceImpl;
import com.vke.core.VKEngine;
import com.vke.core.VkeProperties;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import com.vke.core.rendering2.vulkan.window.VulkanSurface;
import com.vke.core.services2.Services;
import com.vke.core.window2.WindowEvents;
import com.vke.core.window2.service.WindowManager;
import com.vke.impl.event.EngineLifecycleEvents;
import org.lwjgl.system.Configuration;

import java.util.List;

public class VulkanRenderer extends ServiceImpl implements EventListener, Framable, Renderer {

    public static final String BACKEND = "vke:vulkan";
    public static final Logger LOGGER = LoggerFactory.get("Vulkan Renderer");

    private final VulkanRenderSystem sys;
    private final WindowManager wm;
    private final WindowRendererBridge wmBridge;

    VulkanRenderDevice device;

    public VulkanRenderer(VKEngine engine) {
        super(Services.RENDERER, engine);
        Configuration.STACK_SIZE.set(256);

        this.sys = new VulkanRenderSystem(engine, this);
        this.wm = engine.service(Services.WINDOW_MANAGER);
        this.wmBridge = wm.getBridge(BACKEND);
    }

    @SubscribeEvent
    public void onWindowCreated(WindowEvents.WindowCreateEvent e) {
        VulkanSurface surface = wmBridge.getSurface(this, e.window());
    }

    @SubscribeEvent
    public void onPropertiesReady(EngineLifecycleEvents.PropertiesReadyEvent ev) {
        if (VkeProperties.eventBusTraceLogger(engine)) {
            LOGGER.minimumLogLevel(LogLevel.TRACE);
        }
    }

    @Override
    protected void onInitialize() {
        LOGGER.info("Initializing Vulkan Renderer");

        this.device = new VulkanRenderDevice(sys);
    }

    @Override
    public void preFrame() {
        //MemoryStack stack = MemoryStack.stackPush();
    }

    @Override
    public void onDraw() {

    }

    @Override
    public void postFrame() {

    }

    // region Getters
    @Override
    public VulkanRenderSystem renderSystem() {
        return this.sys;
    }
    public VulkanRenderDevice getDevice() {
        return device;
    }
    // endregion

    @Override
    public List<String> dependencies() {
        return List.of(Services.SHADER_COMPILER, Services.ASSET_MANAGER, Services.SCENE_MANAGER, Services.GRAPH_MANAGER);
    }

    @Override
    public void free() {
        this.device.waitIdle();
        this.device.free();
    }
}
