package com.vke.core.parsing.config.schema.elements;

import com.vke.api.parsing.xml.schema.SchemaElementLocation;
import com.vke.api.parsing.xml.schema.SchemaValidationResult;
import com.vke.core.parsing.config.schema.JsonMarker;
import com.vke.core.parsing.config.schema.elements.types.SchemaType;

public class SchemaField extends SchemaElement {
    @JsonMarker("name")
    private String name;
    @JsonMarker("type")
    private SchemaType type;
    @JsonMarker("required")
    private boolean required;

    public SchemaField(ConfigNode node, SchemaHeader ctx) {
        super(node, ctx);
        this.name = Configs.getString(node, "name");
        this.type = SchemaType.getType(node, ctx);
        this.required = Configs.getBoolean(node, "required");
    }

    @Override
    public void validate(ConfigNode node, SchemaValidationResult result, SchemaElementLocation path) {
        path.push(name);
        type.validate(node, result, path);
        path.pop();
    }

    public String getName() {
        return name;
    }

    public SchemaType getType() {
        return type;
    }

    public boolean isRequired() {
        return required;
    }
}
