package com.vke.core.parsing.config.utils;

public record StringConfigValue(String s) implements ConfigValueNode {
    @Override
    public String getValue() {
        return s;
    }
}
