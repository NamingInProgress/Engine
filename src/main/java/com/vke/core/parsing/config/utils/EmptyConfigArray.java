package com.vke.core.parsing.config.utils;

public class EmptyConfigArray implements ConfigArrayNode {
    @Override
    public ConfigNode[] values() {
        return new ConfigNode[0];
    }
}
