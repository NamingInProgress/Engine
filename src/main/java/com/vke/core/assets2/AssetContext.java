package com.vke.core.assets2;

import com.vke.api.assets.InPlaceAsset;
import com.vke.core.Context;
import com.vke.core.ContextWrapper;
import com.vke.core.Identifier;
import com.vke.core.assets2.assetfile.function.AssetFunctions;
import com.vke.core.assets2.assetfile.stage.AssetStage;
import com.vke.core.assets2.convert.AssetConverters;

import java.util.HashMap;

public class AssetContext extends ContextWrapper {
    private final HashMap<Identifier, InPlaceAsset> inPlaceAssets;
    private final HashMap<String, AssetStage> stages;
    private final AssetConverters converters;
    private final AssetFunctions assetFunctions;
    private final Commits commits;

    public AssetContext(Context baseContext) {
        super(baseContext);
        this.inPlaceAssets = new HashMap<>();
        this.stages = new HashMap<>();
        this.converters = new AssetConverters();
        this.assetFunctions = new AssetFunctions();
        this.commits = new Commits();
    }

    public void registerStage(String name, AssetStage stage) {
        stages.put(name, stage);
    }

    public void registerInPlaceAsset(Identifier name, InPlaceAsset asset) {
        inPlaceAssets.put(name, asset);
    }

    public InPlaceAsset resolveInPlaceAsset(Identifier name) {
        return inPlaceAssets.get(name);
    }

    public AssetStage resolveStage(String name) {
        return stages.get(name);
    }

    public AssetFunctions getAssetFunctions() {
        return assetFunctions;
    }

    public AssetConverters getConverters() {
        return converters;
    }

    public Commits getCommits() {
        return commits;
    }
}
