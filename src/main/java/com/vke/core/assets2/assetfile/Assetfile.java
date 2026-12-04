package com.vke.core.assets2.assetfile;

import com.vke.core.assets2.assetfile.block.MatchExprBlock;
import com.vke.core.assets2.assetfile.block.Template;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class Assetfile {
    private final HashMap<String, Template> templates = new HashMap<>();
    private final ArrayList<MatchExprBlock> matchBlocks = new ArrayList<>();

    public void putTemplate(String name, Template template) {
        templates.put(name, template);
    }

    public void addMatchBlock(MatchExprBlock block) {
        matchBlocks.add(block);
    }

    public List<MatchExprBlock> getMatchBlocks() {
        return matchBlocks;
    }

    public Template findTemplate(String templateName) {
        return templates.get(templateName);
    }
}
