package com.vke.core.parsing.config.xml.nodes;

public class XmlBooleanNode implements ConfigBooleanNode {
    private final boolean value;

    public XmlBooleanNode(boolean value) {
        this.value = value;
    }

    @Override
    public boolean getBoolean() {
        return value;
    }

    @Override
    public Type getType() {
        return Type.Boolean;
    }
}
