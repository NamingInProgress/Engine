package com.vke.api.parsing.xml.schema;

import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.parsing.config.schema.VkeSchema;

import java.io.IOException;

public interface XmlSchema {
    SchemaValidationResult validate(XmlNode root, Identifier identifier);

    static XmlSchema readVke(XmlDocument schemaDocument, FileIdentifier filename) throws IOException {
        return new VkeSchema(schemaDocument, filename);
    }
}
