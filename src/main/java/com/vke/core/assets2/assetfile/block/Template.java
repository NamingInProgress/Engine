package com.vke.core.assets2.assetfile.block;

public class Template {
    private final String name;
    private final Block block;

    public Template(String name, Block block) {
        this.name = name;
        this.block = block;
    }

    public String getName() {
        return name;
    }

    public Block getBlock() {
        return block;
    }
}
