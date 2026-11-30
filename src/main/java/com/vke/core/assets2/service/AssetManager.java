package com.vke.core.assets2.service;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.BundleExchange;
import com.vke.api.services2.PinnedService;
import com.vke.core.Identifier;

public interface AssetManager extends PinnedService {
    AssetHandle<?> getAsset(Identifier name);
    AssetHandle<?> getAsset(String name);

    BundleExchange beginBundleExchange();
}
