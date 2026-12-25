package com.vke.api.rendering2.renderer.target;

import com.vke.api.event2.EventBus;
import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.rendering2.RenderSystem;
import com.vke.api.rendering2.renderer.swapchain.Swapchain;
import com.vke.api.rendering2.renderer.swapchain.VSyncMode;
import com.vke.api.rendering2.renderer.sync.Semaphore;
import com.vke.api.rendering2.renderer.textures.Texture;
import com.vke.api.window2.Window;
import com.vke.core.rendering2.target.service.RenderTargetManager;
import com.vke.core.rendering2.vulkan.FrameCounter;
import com.vke.core.services2.Services;
import com.vke.core.window2.WindowEvents;
import com.vke.core.window2.service.WindowManager;

public class WindowRenderTarget extends RenderTarget implements EventListener {
    private final WindowManager wm;
    private final FrameCounter fc;
    private final Window window;
    private final Swapchain swapchain;
    public final Semaphore[] imageAvailable;

    public WindowRenderTarget(RenderSystem sys, RenderTargetManager tm, Window window, Swapchain swapchain,
                              Semaphore[] imageAvailable) {
        super(tm);
        this.wm = sys.service(Services.WINDOW_MANAGER);
        this.fc = sys.frameCounter();
        this.window = window;
        this.swapchain = swapchain;
        this.imageAvailable = imageAvailable;

        EventBus bus = sys.service(Services.EVENT_BUS);
        bus.register(this);
    }

    public Semaphore getImageAvailable() {
        return imageAvailable[fc.getFrameIndex()];
    }

    public Semaphore getRenderFinished() {
        return swapchain.getRenderFinished();
    }

    public boolean acquireImage() {
        return swapchain.acquireNextImage(imageAvailable[fc.getFrameIndex()]);
    }

    @SubscribeEvent
    public void onFbResize(WindowEvents.FramebufferResizedEvent ev) {
        swapchain.resize(ev.width(), ev.height());
    }

    public boolean canRender() {
        return window.canRender();
    }

    public void setVSyncMode(VSyncMode vsync) {
        swapchain.setVSync(vsync);
    }
    public VSyncMode getVSyncMode() {
        return swapchain.getVSyncMode();
    }
    public Texture[] renderTargets() {
        return swapchain.allTextures();
    }

    @Override
    public Texture renderTarget() {
        return swapchain.renderTexture();
    }

    public Window.WindowId windowId() {
        return this.window.id();
    }

    public Swapchain getSwapchain() {
        return swapchain;
    }

    @Override
    public void free() {
        swapchain.free();
        wm.destroyWindow(window.id());
    }
}
