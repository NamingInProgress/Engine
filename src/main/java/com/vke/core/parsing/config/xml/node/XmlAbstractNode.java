package com.vke.core.parsing.config.xml.node;

import com.vke.api.parsing.xml.node.XmlContent;
import com.vke.api.parsing.xml.node.XmlMissingContent;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public abstract class XmlAbstractNode implements XmlNode {
    protected final Identifier name;
    protected final XmlNode parent;
    protected final List<XmlNode> children;
    protected final Map<Identifier, XmlContent> attrs;

    public XmlAbstractNode(Identifier name, XmlNode parent) {
        this.name = name;
        this.parent = parent;
        this.children = new ArrayList<>();
        this.attrs = new HashMap<>();
    }

    public void addChild(XmlNode child) {
        children.add(child);
    }

    public void addAttr(Identifier name, XmlContent content) {
        attrs.put(name, content);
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
        return XmlContent.MISSING;
    }

    @Override
    public XmlContent getAttr(Identifier attr) {
        XmlContent a = attrs.get(attr);
        if(a != null) {
            return a;
        }
        return XmlContent.MISSING;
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
