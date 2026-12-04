package com.vke.core.assets2.convert;

import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.data.ResolvedAssetData;

import java.io.IOException;

public interface AssetConverter {
    String from();
    String to();
    ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException;
}
