package com.vke.core.assets2.service;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.BundleExchange;
import com.vke.api.services2.ServiceAPI;
import com.vke.api.services2.ServiceImpl;
import com.vke.core.Identifier;

public class AssetManagerAPI extends ServiceAPI implements AssetManager {
    public AssetManagerAPI(ServiceImpl baseImpl) {
        super(baseImpl.getId(), baseImpl);
    }

    private AssetManager getImpl() {
        return getImplementation();
    }

    @Override
    public <T> AssetHandle<T> getAsset(Identifier name) {
        return getImpl().getAsset(name);
    }

    @Override
    public <T> AssetHandle<T> getAsset(String name) {
        return getImpl().getAsset(name);
    }

    @Override
    public BundleExchange beginBundleExchange() {
        return getImpl().beginBundleExchange();
    }
}
