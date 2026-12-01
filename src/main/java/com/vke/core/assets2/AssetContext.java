package com.vke.core.assets2;

import com.vke.api.assets.InPlaceAsset;
import com.vke.core.Context;
import com.vke.core.ContextWrapper;
import com.vke.core.Identifier;
import com.vke.core.assets2.assetfile.function.AssetFunctions;

import java.util.HashMap;

public class AssetContext extends ContextWrapper {
    private final HashMap<String, AssetProtocol<?>> protocols;
    private final HashMap<Identifier, InPlaceAsset> inPlaceAssets;
    private final AssetFunctions assetFunctions;

    public AssetContext(Context baseContext) {
        super(baseContext);
        this.protocols = new HashMap<>();
        this.inPlaceAssets = new HashMap<>();
        this.assetFunctions = new AssetFunctions();
    }

    public void registerInPlaceAsset(Identifier name, InPlaceAsset asset) {
        inPlaceAssets.put(name, asset);
    }

    public void registerProtocol(AssetProtocol<?> protocol) {
        this.protocols.put(protocol.getName(), protocol);
    }

    public AssetProtocol<?> resolveProtocol(String name) {
        return protocols.get(name);
    }

    public InPlaceAsset resolveInPlaceAsset(Identifier name) {
        return inPlaceAssets.get(name);
    }

    public AssetFunctions getAssetFunctions() {
        return assetFunctions;
    }
}
