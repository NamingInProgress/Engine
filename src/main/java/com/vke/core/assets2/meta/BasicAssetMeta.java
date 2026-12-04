package com.vke.core.assets2.meta;

import com.vke.api.assets.AssetMeta;
import com.vke.core.Identifier;

public class BasicAssetMeta implements AssetMeta {
    private final String bundleName;
    private final Identifier assetName;

    public BasicAssetMeta(String bundleName, Identifier assetName) {
        this.bundleName = bundleName;
        this.assetName = assetName;
    }

    @Override
    public String getBundleName() {
        return bundleName;
    }

    @Override
    public Identifier getAssetName() {
        return assetName;
    }
}
