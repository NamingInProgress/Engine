package com.vke.core.assets2.service;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.BundleExchange;
import com.vke.core.Context;
import com.vke.core.Identifier;

import java.util.List;

public class AssetManagerScopedImpl implements AssetManager {
    private final Context context;
    private final AssetManagerBaseImpl base;

    public AssetManagerScopedImpl(Context context, AssetManagerBaseImpl base) {
        this.context = context;
        this.base = base;
    }

    @Override
    public <T> AssetHandle<T> getAsset(Identifier name) {
        return base.getAsset(name);
    }

    @Override
    public <T> AssetHandle<T> getAsset(String name) {
        return base.getAsset(context.id(name));
    }

    @Override
    public BundleExchange beginBundleExchange() {
        return base.beginBundleExchange();
    }

    @Override
    public String getId() {
        return base.getId();
    }

    @Override
    public List<String> dependencies() {
        return base.dependencies();
    }

    @Override
    public void free() {

    }
}
