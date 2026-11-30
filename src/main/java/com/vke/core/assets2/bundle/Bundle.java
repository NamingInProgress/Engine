package com.vke.core.assets2.bundle;

import com.vke.api.assets.AssetHandle;
import com.vke.core.Identifier;
import com.vke.core.assets2.Assets;

import java.io.IOException;
import java.util.HashMap;

public class Bundle {
    private final Identifier bundleName;
    private final HashMap<String, AssetHandle<?>> handles;

    public Bundle(Identifier name) {
        this.bundleName = name;
        this.handles = new HashMap<>();
    }

    public String getNamespace() {
        return bundleName.getNamespace();
    }

    public void extend(Bundle bundle) {
        if (!bundle.getNamespace().equals(getNamespace())) {
            Assets.LOGGER.error("Cannot extend bundles of different namespaces ('%s' and '%s')!", getNamespace(), bundle.getNamespace());
            return;
        }
        handles.putAll(bundle.handles);
    }

    public void insertAsset(AssetHandle<?> assetHandle) {
        Identifier assetName = assetHandle.getMeta().getAssetName();
        if (!assetName.getNamespace().equals(getNamespace())) {
            Assets.LOGGER.error("Tried to insert an asset from namespace '%s' into bundle '%s' which has namespace '%s'! iiiiimpossible!", assetName.getNamespace(), bundleName, bundleName.getNamespace());
            return;
        }
        handles.put(assetName.getPath(), assetHandle);
    }

    public void preload() {

    }

    public void unload() {
        for (AssetHandle<?> handle : handles.values()) {
            handle.free();
        }
    }
}
