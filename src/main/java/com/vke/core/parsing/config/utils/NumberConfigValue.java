package com.vke.core.parsing.config.utils;

public record NumberConfigValue(float value) implements ConfigNumberNode {
    @Override
    public float getNumber() {
        return value;
    }
}
