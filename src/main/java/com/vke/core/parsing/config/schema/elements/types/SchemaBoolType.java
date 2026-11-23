package com.vke.core.parsing.config.schema.elements.types;

import com.vke.api.parsing.xml.schema.SchemaElementLocation;
import com.vke.api.parsing.xml.schema.SchemaValidationResult;
import com.vke.core.parsing.config.schema.elements.SchemaHeader;

public class SchemaBoolType extends SchemaType {
    public SchemaBoolType(ConfigNode node, SchemaHeader ctx) {
        super(node, ctx);
        this.type = Type.Boolean;
    }

    @Override
    public void validate(ConfigNode node, SchemaValidationResult result, SchemaElementLocation path) {
        if (!(node instanceof ConfigBooleanNode)) {
            result.addError(SchemaValidationResult.ValidationError.illegalType(node, ConfigNode.Type.Boolean, path));
        }
    }
}
