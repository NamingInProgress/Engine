package com.vke.core.parsing.config.xml.nodes;

public class XmlNumberNode implements ConfigNumberNode {
    private final float value;

    public XmlNumberNode(float value) {
        this.value = value;
    }

    @Override
    public float getNumber() {
        return value;
    }
}
