package com.vke.core.parsing.config.xml.node;

import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;

public class XmlMetaNode extends XmlAbstractNode {
    public XmlMetaNode(Identifier name, XmlNode parent) {
        super(name, parent);
    }

    @Override
    public boolean isMeta() {
        return true;
    }
}
