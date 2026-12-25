package com.vke.core.rendering2.vulkan.target.service;

import com.vke.api.rendering2.renderer.swapchain.VSyncMode;
import com.vke.api.rendering2.renderer.target.RenderTarget;
import com.vke.api.rendering2.renderer.target.TextureRenderTarget;
import com.vke.api.rendering2.renderer.target.WindowRenderTarget;
import com.vke.api.rendering2.service.Renderer;
import com.vke.api.services2.ServiceImpl;
import com.vke.api.window2.Window;
import com.vke.api.window2.WindowConfig;
import com.vke.core.VKEngine;
import com.vke.core.rendering2.target.service.RenderTargetManager;
import com.vke.core.rendering2.vulkan.FrameCounter;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.VulkanRenderer;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import com.vke.core.rendering2.vulkan.swapchain.VulkanSwapchain;
import com.vke.core.rendering2.vulkan.sync.VulkanSemaphore;
import com.vke.core.rendering2.vulkan.texture.VulkanTexture;
import com.vke.core.rendering2.vulkan.window.VulkanSurface;
import com.vke.core.services2.Services;
import com.vke.core.window2.service.WindowManager;
import com.vke.utils.Utils;

import java.util.ArrayList;
import java.util.List;

public class VulkanRenderTargetManager extends ServiceImpl implements RenderTargetManager {

    private final List<RenderTarget> targets = new ArrayList<>();

    private final List<TextureRenderTarget> textureTargets = new ArrayList<>();
    private final List<WindowRenderTarget> windowTargets = new ArrayList<>();

    private VulkanRenderSystem sys;
    private VulkanRenderDevice device;
    private FrameCounter fc;
    private WindowManager wm;

    public VulkanRenderTargetManager(VKEngine engine) {
        super(Services.RENDER_TARGET_MANAGER, engine);
    }

    @Override
    protected void onInitialize() {
        Renderer renderer = engine.service(Services.RENDERER);
        this.wm = engine.service(Services.WINDOW_MANAGER);
        this.sys = (VulkanRenderSystem) renderer.renderSystem();
        this.fc = sys.frameCounter();
        this.device = sys.device();
    }

    private <T extends RenderTarget> void insert(List<T> list, T target) {
        list.add(target);
        list.sort((a, b) -> {
            if (a instanceof TextureRenderTarget && b instanceof WindowRenderTarget) return -1;
            return Integer.compare(b.getPriority(), a.getPriority());
        });
    }

    @Override
    public TextureRenderTarget createTextureTarget() {
        if (Utils.TRUE) throw new IllegalStateException("Not yet implemented");
        VulkanTexture tex = device.createTexture(null);
        return null;
    }

    @Override
    public WindowRenderTarget createWindowTarget(WindowConfig config, VSyncMode vsync) {
        Window window = wm.createWindow(config);
        VulkanSurface surface = wm.getBridge(VulkanRenderer.BACKEND).getSurface(sys, window);
        VulkanSwapchain swapchain = new VulkanSwapchain(sys, surface, vsync);
        VulkanSemaphore[] imageAcquired = new VulkanSemaphore[fc.getFramesInFlight()];
        for (int i = 0; i < imageAcquired.length; i++) {
            imageAcquired[i] = new VulkanSemaphore(sys);
        }
        var target = new WindowRenderTarget(sys, this, window, swapchain, imageAcquired);
        targets.add(target);
        return target;
    }

    @Override
    public void setEnabled(RenderTarget target, boolean enabled) {
        if (enabled) {
            if (target instanceof WindowRenderTarget t) {
                insert(windowTargets, t);
            } else {
                insert(textureTargets, (TextureRenderTarget) target);
            }
        } else {
            if (target instanceof WindowRenderTarget t) {
                windowTargets.remove(t);
            } else {
                textureTargets.remove((TextureRenderTarget) target);
            }
        }
    }

    @Override
    public List<RenderTarget> getRenderTargets() {
        return targets;
    }

    @Override
    public List<TextureRenderTarget> getActiveTextureTargets() {
        return textureTargets;
    }

    @Override
    public List<WindowRenderTarget> getActiveWindowTargets() {
        return windowTargets;
    }

    @Override
    public List<String> dependencies() {
        return List.of();
    }

    @Override
    public void free() {
        for (RenderTarget target : targets) {
            target.free();
        }
    }
}
