package com.vke.api.rendering2.service;

import com.vke.api.rendering2.RenderSystem;
import com.vke.api.services2.ServiceAPI;
import com.vke.api.services2.ServiceImpl;

public class RendererAPI extends ServiceAPI implements Renderer {

    public RendererAPI(ServiceImpl baseImpl) {
        super(baseImpl.getId(), baseImpl);
    }

    private Renderer getImpl() {
        return getImplementation();
    }

    @Override
    public RenderSystem renderSystem() {
        return getImpl().renderSystem();
    }
}
