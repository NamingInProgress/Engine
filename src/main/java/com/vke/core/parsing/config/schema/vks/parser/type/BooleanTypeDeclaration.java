package com.vke.core.parsing.config.schema.vks.parser.type;

import java.util.Map;

public class BooleanTypeDeclaration implements VksTypeDeclaration {
    @Override
    public Map<String, ? extends ConfigNode> buildDescendantsMap() {
        return Map.of();
    }
}
