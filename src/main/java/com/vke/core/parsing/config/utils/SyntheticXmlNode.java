package com.vke.core.parsing.config.utils;

import com.vke.api.parsing.xml.node.XmlContent;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;

import java.util.List;
import java.util.Map;

public class SyntheticXmlNode implements XmlNode {
    private final Identifier name;
    private final XmlContent content;
    private final Map<Identifier, XmlContent> attrs;
    private final XmlNode parent;
    private final List<XmlNode> children;

    public SyntheticXmlNode(Identifier name, XmlContent content, Map<Identifier, XmlContent> attrs, XmlNode parent, List<XmlNode> children) {
        this.name = name;
        this.content = content;
        this.attrs = attrs;
        this.parent = parent;
        this.children = children;
    }

    @Override
    public Identifier getName() {
        return name;
    }

    @Override
    public boolean isMeta() {
        return false;
    }

    @Override
    public XmlContent getContent() {
        return content;
    }

    @Override
    public XmlContent getAttr(Identifier attr) {
        return attrs.get(attr);
    }

    @Override
    public XmlNode up() {
        return parent;
    }

    @Override
    public List<XmlNode> down() {
        return children;
    }

    @Override
    public Map<Identifier, XmlContent> getAttrs() {
        return attrs;
    }
}
