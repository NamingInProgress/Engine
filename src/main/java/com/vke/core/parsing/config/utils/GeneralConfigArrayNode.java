package com.vke.core.parsing.config.utils;

public class GeneralConfigArrayNode implements ConfigArrayNode {
    private final ConfigNode[] arr;

    public GeneralConfigArrayNode(ConfigNode[] arr) {
        this.arr = arr;
    }

    @Override
    public ConfigNode[] values() {
        return arr;
    }
}
