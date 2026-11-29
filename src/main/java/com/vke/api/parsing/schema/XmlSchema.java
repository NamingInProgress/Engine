package com.vke.api.parsing.schema;

import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;

public interface XmlSchema {
    SchemaValidationResult validate(XmlNode root, Identifier identifier);
}
