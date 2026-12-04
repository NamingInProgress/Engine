package com.vke.core.assets2.assetfile.stage;

import com.vke.core.assets2.data.AssetData;
import com.vke.core.assets2.data.ResolvedAssetData;

import java.io.IOException;

public interface AssetTransformer {
    AssetData transform(AssetData data) throws IOException;
}
