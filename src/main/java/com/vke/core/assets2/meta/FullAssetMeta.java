package com.vke.core.assets2.meta;

import com.vke.api.assets.AssetMeta;
import com.vke.core.Identifier;

public class FullAssetMeta implements AssetMeta {
    private final String protocol;
    private final String bundleName;
    private final Identifier assetName;

    public FullAssetMeta(String protocol, String bundleName, Identifier assetName) {
        this.protocol = protocol;
        this.bundleName = bundleName;
        this.assetName = assetName;
    }

    @Override
    public String getProtocol() {
        return protocol;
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
