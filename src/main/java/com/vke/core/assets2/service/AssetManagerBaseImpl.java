package com.vke.core.assets2.service;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.BundleExchange;
import com.vke.api.event.EventBus;
import com.vke.api.services2.ServiceImpl;
import com.vke.core.Identifier;
import com.vke.core.VKEngine;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.AssetEvents;
import com.vke.core.assets2.bundle.Bundles;
import com.vke.core.services2.Services;

import java.util.List;

public class AssetManagerBaseImpl extends ServiceImpl implements AssetManager {
    private EventBus ev;
    private AssetContext context;
    private Scoped<Bundles> bundles;

    public AssetManagerBaseImpl(VKEngine engine) {
        super(Services.ASSET_MANAGER, engine);
    }

    @Override
    protected void onInitialize() {
        this.ev = engine.EVENT_BUS;
        this.context = new AssetContext(engine);
        ev.fire(new AssetEvents.PreInit(context));
    }

    @Override
    public AssetHandle<?> getAsset(Identifier name) {
        return null;
    }

    @Override
    public AssetHandle<?> getAsset(String name) {
        return null;
    }

    @Override
    public BundleExchange beginBundleExchange() {
        return null;
    }

    @Override
    public List<String> dependencies() {
        return List.of();
    }

    @Override
    public void free() {

    }
}
