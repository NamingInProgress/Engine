package com.vke.core.rendering2.target.service;

import com.vke.api.rendering2.renderer.swapchain.VSyncMode;
import com.vke.api.rendering2.renderer.target.RenderTarget;
import com.vke.api.rendering2.renderer.target.TextureRenderTarget;
import com.vke.api.rendering2.renderer.target.WindowRenderTarget;
import com.vke.api.services2.PinnedService;
import com.vke.api.window2.WindowConfig;

import java.util.List;

public interface RenderTargetManager extends PinnedService {
    TextureRenderTarget createTextureTarget(); // TODO: Create info type shit
    WindowRenderTarget createWindowTarget(WindowConfig config, VSyncMode vsync);

    void setEnabled(RenderTarget target, boolean enabled);

    /**
     * The method used for querrying all render targets
     * @return An unordered list of registered render targets
     */
    List<RenderTarget> getRenderTargets();

    /**
     * The method used for querrying for enabled texture render targets
     * @return An ordered list of enabled texture render targets
     */
    List<TextureRenderTarget> getActiveTextureTargets();

    /**
     * The method used for querrying for enabled window render targets
     * @return An ordered list of enabled window render targets
     */
    List<WindowRenderTarget> getActiveWindowTargets();
}
