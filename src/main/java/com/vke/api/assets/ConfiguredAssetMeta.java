package com.vke.api.assets;

import com.vke.api.parsing.xml.node.XmlNode;

public interface ConfiguredAssetMeta extends AssetMeta {
    XmlNode getConfiguration();
}
