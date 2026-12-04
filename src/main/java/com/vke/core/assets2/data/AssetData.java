package com.vke.core.assets2.data;

import com.vke.api.assets.AssetMeta;

public sealed interface AssetData permits ResolvedAssetData, UnresolvedAssetData {
    String getProtocol();

    AssetMeta getAssetMeta();
}
