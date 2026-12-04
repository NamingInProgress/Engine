package com.vke.core.assets2.data;

import com.vke.api.assets.AssetMeta;

public record ResolvedAssetData(String protocol, Object data, AssetMeta meta) implements AssetData {
    public Object data() {
        return data;
    }

    @SuppressWarnings("unchecked")
    public <T> T getDataAs() {
        return (T) data;
    }

    public ResolvedAssetData reinterpret(String protocol) {
        return new ResolvedAssetData(protocol, data, meta);
    }

    @Override
    public String getProtocol() {
        return protocol;
    }

    @Override
    public AssetMeta getAssetMeta() {
        return meta;
    }
}
