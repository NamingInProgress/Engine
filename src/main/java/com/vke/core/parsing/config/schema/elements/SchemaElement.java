package com.vke.core.parsing.config.schema.elements;

import com.vke.api.parsing.xml.schema.SchemaElementLocation;
import com.vke.api.parsing.xml.schema.SchemaValidationResult;

public abstract class SchemaElement {
    public SchemaElement(ConfigNode node, SchemaHeader header) {

    }

    public abstract void validate(ConfigNode node, SchemaValidationResult result, SchemaElementLocation path);
}
