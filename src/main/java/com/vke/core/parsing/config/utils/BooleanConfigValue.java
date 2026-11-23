package com.vke.core.parsing.config.utils;

public record BooleanConfigValue(boolean value) implements ConfigBooleanNode {
    @Override
    public boolean getBoolean() {
        return value;
    }

    @Override
    public Type getType() {
        return Type.Boolean;
    }
}
