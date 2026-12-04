package com.vke.api.parsing.xml.node;

import com.vke.core.Identifier;

import java.util.List;
import java.util.Map;
import java.util.Objects;

public interface XmlNode {
    String DEFAULT_NAMESPACE = "xml";

    static Identifier ensureNamespace(Identifier identifier, String namespace) {
        if (DEFAULT_NAMESPACE.equals(identifier.getNamespace())) {
            return new Identifier(namespace, identifier.getPath());
        }
        return identifier;
    }

    default String describePositionInDoc() {
        return "";
    }
    Identifier getName();
    boolean isMeta();
    XmlContent getContent();
    default String getContentText() {
        return getContent().asStringOption().expect("Text content must exist!");
    }

    default XmlContent getAttr(String attr) {
        return getAttr(Identifier.ofSafe(attr, DEFAULT_NAMESPACE));
    }
    XmlContent getAttr(Identifier attr);
    default String getAttrText(String attr) {
        return getAttr(attr).asStringOption().expect("Attribute '" + attr + "' must exist!");
    }

    XmlNode up();
    List<XmlNode> down();

    default XmlNode find(String name) {
        return find(Identifier.ofSafe(name, DEFAULT_NAMESPACE));
    }

    default XmlNode find(Identifier name) {
        for (XmlNode child : down()) {
            if (Objects.equals(name, child.getName())) {
                return child;
            }
        }
        return null;
    }

    Map<Identifier, XmlContent> getAttrs();
}
