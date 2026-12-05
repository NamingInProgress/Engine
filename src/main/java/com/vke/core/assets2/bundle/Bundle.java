package com.vke.core.assets2.bundle;

import com.vke.api.assets.AssetHandle;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetEvents;
import com.vke.core.assets2.Assets;
import com.vke.core.assets2.service.AssetManagerBaseImpl;
import com.vke.core.thread.Task;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

public class Bundle {
    private final Identifier bundleName;
    private final HashMap<String, AssetHandle<?>> handles;
    private final AssetManagerBaseImpl baseImpl;

    public Bundle(Identifier name, AssetManagerBaseImpl baseImpl) {
        this.bundleName = name;
        this.baseImpl = baseImpl;
        this.handles = new HashMap<>();
    }

    public String getNamespace() {
        return bundleName.getNamespace();
    }

    public Identifier getBundleName() {
        return bundleName;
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

    public synchronized void preload(Context context, Runnable onLoadingComplete) {
        int totalAssets = handles.size();
        baseImpl.getAssetThread().addTask(() -> {
            AssetEvents.BundleLoad bundleLoadEvent = new AssetEvents.BundleLoad(bundleName, totalAssets);
            baseImpl.fireEvent(bundleLoadEvent);
            int pos = 0;
            for (AssetHandle<?> handle : handles.values()) {
                try {
                    handle.acquire(context);
                } catch (IOException e) {
                    context.throwException(e, "loading asset: " + handle.getMeta().getAssetName());
                }
                baseImpl.fireEvent(new AssetEvents.AssetLoaded(handle, bundleLoadEvent, pos));
                pos++;
            }
            baseImpl.fireEvent(new AssetEvents.BundleLoaded(bundleName, totalAssets));
            if (onLoadingComplete != null) {
                onLoadingComplete.run();
            }
        });
    }

    public void unload() {
        int totalAssets = handles.size();
        baseImpl.fireEvent(new AssetEvents.BundleUnload(bundleName, totalAssets));
        int pos = 0;
        for (AssetHandle<?> handle : handles.values()) {
            handle.free();
            baseImpl.fireEvent(new AssetEvents.AssetUnloaded(handle, pos));
            pos++;
        }
        baseImpl.fireEvent(new AssetEvents.BundleUnloaded(bundleName, totalAssets));
    }

    public AssetHandle<?> findAsset(String assetName) {
        return handles.get(assetName);
    }

    @Override
    public boolean equals(Object obj) {
        if (obj instanceof Bundle other) {
            return Objects.equals(bundleName, other.bundleName);
        }
        return false;
    }

    @Override
    public int hashCode() {
        return bundleName.hashCode();
    }
}
