package com.vke.api.parsing.xml.schema;

import com.vke.api.parsing.xml.ConfigDocument;
import com.vke.core.FileIdentifier;
import com.vke.core.parsing.config.schema.VkeSchema;

public interface ConfigSchema {
    SchemaValidationResult validate(ConfigNode root, FileIdentifier identifier);

    static ConfigSchema readVke(ConfigDocument schemaDocument, FileIdentifier filename) throws ConfigParser.ConfigParseException {
        return new VkeSchema(schemaDocument, filename);
    }
}
