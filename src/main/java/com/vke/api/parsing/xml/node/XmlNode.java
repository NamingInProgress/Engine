package com.vke.api.parsing.xml.node;

import java.util.List;
import java.util.Objects;

public interface XmlNode {
    String getName();

    XmlContent getContent();
    default String getContentText() {
        return getContent().asStringOption().expect("Text content must exist!");
    }

    XmlContent getAttr(String attr);
    default String getAttrText(String attr) {
        return getAttr(attr).asStringOption().expect("Attribute '" + attr + "' must exist!");
    }

    XmlNode up();
    List<XmlNode> down();

    default XmlNode find(String name) {
        for (XmlNode child : down()) {
            if (Objects.equals(name, child.getName())) {
                return child;
            }
        }
        return null;
    }
}
