package com.vke.core.assets.pipeline.stages;

import com.vke.core.parsing.config.utils.EmptyConfigArray;

public abstract class ParameterizedStage implements PipelineStage {
    protected final ConfigArrayNode arguments;

    public ParameterizedStage(ConfigNode node) {
        if (node.hasField("arguments")) {
            arguments = node.getArray("arguments");
        } else {
            arguments = new EmptyConfigArray();
        }
    }
}
