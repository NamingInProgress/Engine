package com.vke.core.assets2.assetfile.stage.builtin;

import com.vke.core.assets2.AssetContext;

public class __BuiltinStages {
    public static void register(AssetContext context) {
        context.registerStage("rename", new Rename());
        context.registerStage("decode", new Decode());
        context.registerStage("convert", new Convert());
        context.registerStage("if", new If());
        context.registerStage("ignore", new Ignore());
        context.registerStage("mksh", new Mksh());
        context.registerStage("mkfid", new Mkfid());
        context.registerStage("reinterpret", new Reinterpret());
    }
}
