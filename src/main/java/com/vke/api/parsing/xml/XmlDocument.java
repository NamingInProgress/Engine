package com.vke.api.parsing.xml;

import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.parsing.xml.schema.SchemaMismatchException;
import com.vke.api.parsing.xml.schema.XmlSchema;
import com.vke.core.Identifier;

public interface XmlDocument {
    Identifier getAssetName();
    XmlNode getRoot();
    default void validate(XmlSchema schema) throws SchemaMismatchException {
        schema.validate(getRoot(), getAssetName());
    }
}
