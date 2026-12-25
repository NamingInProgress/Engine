package com.vke.core.rendering2.target.service;

import com.vke.api.rendering2.renderer.swapchain.VSyncMode;
import com.vke.api.rendering2.renderer.target.RenderTarget;
import com.vke.api.rendering2.renderer.target.TextureRenderTarget;
import com.vke.api.rendering2.renderer.target.WindowRenderTarget;
import com.vke.api.services2.ServiceAPI;
import com.vke.api.services2.ServiceImpl;
import com.vke.api.window2.WindowConfig;

import java.util.List;

public class RenderTargetManagerAPI extends ServiceAPI implements RenderTargetManager {
    public RenderTargetManagerAPI(ServiceImpl baseImpl) {
        super(baseImpl.getId(), baseImpl);
    }

    private RenderTargetManager getImpl() {
        return getImplementation();
    }

    @Override
    public TextureRenderTarget createTextureTarget() {
        return getImpl().createTextureTarget();
    }

    @Override
    public WindowRenderTarget createWindowTarget(WindowConfig config, VSyncMode vsync) {
        return getImpl().createWindowTarget(config, vsync);
    }

    @Override
    public void setEnabled(RenderTarget target, boolean enabled) {
        getImpl().setEnabled(target, enabled);
    }

    @Override
    public List<RenderTarget> getRenderTargets() {
        return getImpl().getRenderTargets();
    }

    @Override
    public List<TextureRenderTarget> getActiveTextureTargets() {
        return getImpl().getActiveTextureTargets();
    }

    @Override
    public List<WindowRenderTarget> getActiveWindowTargets() {
        return getImpl().getActiveWindowTargets();
    }
}
