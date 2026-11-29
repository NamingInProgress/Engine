package com.vke.core.parsing.config.xml;

import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;

public class VkeXmlDocument implements XmlDocument {
    private final Identifier assetName;
    private final XmlNode root;

    public VkeXmlDocument(Identifier assetName, XmlNode root) {
        this.assetName = assetName;
        this.root = root;
    }

    @Override
    public Identifier getAssetName() {
        return assetName;
    }

    @Override
    public XmlNode getRoot() {
        return root;
    }
}
