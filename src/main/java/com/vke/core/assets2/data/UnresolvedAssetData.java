package com.vke.core.assets2.data;

import com.vke.api.assets.AssetMeta;
import com.vke.core.FileIdentifier;

public record UnresolvedAssetData(String protocol, FileIdentifier fid, AssetMeta meta) implements AssetData {
    @Override
    public String getProtocol() {
        return protocol;
    }

    @Override
    public AssetMeta getAssetMeta() {
        return meta;
    }
}
