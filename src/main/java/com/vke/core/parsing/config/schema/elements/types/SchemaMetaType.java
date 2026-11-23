package com.vke.core.parsing.config.schema.elements.types;

import com.vke.api.parsing.xml.schema.SchemaElementLocation;
import com.vke.api.parsing.xml.schema.SchemaValidationResult;
import com.vke.core.parsing.config.schema.elements.SchemaHeader;

public class SchemaMetaType extends SchemaType {
    public SchemaMetaType(ConfigNode node, SchemaHeader ctx) {
        super(node, ctx);
    }

    @Override
    public void validate(ConfigNode node, SchemaValidationResult result, SchemaElementLocation path) {
        //this is always valid
    }
}
