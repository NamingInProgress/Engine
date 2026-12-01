package com.vke.api.assets;

import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.assets2.AssetContext;

import java.io.IOException;

public interface InPlaceAsset {
    AssetHandle<?> createAssetHandle(AssetContext context, XmlNode node, String namespace, String bundleName) throws IOException;
}
