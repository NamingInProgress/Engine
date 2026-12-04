package com.vke.core.assets2.meta;

import com.vke.api.assets.ConfiguredAssetMeta;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;

public class FullAssetMeta extends BasicAssetMeta implements ConfiguredAssetMeta {
    private final XmlNode config;

    public FullAssetMeta(String bundleName, Identifier assetName, XmlNode config) {
        super(bundleName, assetName);
        this.config = config;
    }

    @Override
    public XmlNode getConfiguration() {
        return config;
    }
}
