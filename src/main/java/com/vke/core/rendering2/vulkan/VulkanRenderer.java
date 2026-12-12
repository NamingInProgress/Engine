package com.vke.core.rendering2.vulkan;

import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.framable.Framable;
import com.vke.api.logger.LogLevel;
import com.vke.api.logger.Logger;
import com.vke.api.services2.ServiceImpl;
import com.vke.core.VKEngine;
import com.vke.core.VkeProperties;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.services2.Services;
import com.vke.impl.event.EngineLifecycleEvents;
import org.lwjgl.system.Configuration;
import org.lwjgl.vulkan.VK14;

import java.util.List;

public class VulkanRenderer extends ServiceImpl implements EventListener, Framable {

    public static final Logger LOGGER = LoggerFactory.get("Vulkan Renderer");

    public VulkanRenderer(VKEngine engine) {
        super(Services.RENDERER, engine);
        Configuration.STACK_SIZE.set(256);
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
    }

    @Override
    public List<String> dependencies() {
        return List.of();
    }

    @Override
    public void free() {

    }
}
