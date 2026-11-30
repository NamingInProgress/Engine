package com.vke.core.assets2.assetfile;

import com.vke.core.assets2.assetfile.block.MatchExprBlock;
import com.vke.core.assets2.assetfile.block.Template;

import java.util.ArrayList;
import java.util.HashMap;

public class Assetfile {
    private HashMap<String, Template> templates;
    private ArrayList<MatchExprBlock> matchBlocks;

    public void putTemplate(String name, Template template) {
        templates.put(name, template);
    }

    public void addMatchBlock(MatchExprBlock block) {
        matchBlocks.add(block);
    }
}
