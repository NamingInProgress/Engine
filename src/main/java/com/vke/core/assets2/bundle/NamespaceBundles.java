package com.vke.core.assets2.bundle;

import com.vke.api.assets.AssetHandle;
import com.vke.core.Identifier;
import com.vke.core.assets2.service.AssetManagerBaseImpl;
import com.vke.utils.io.Disposable;

import java.util.ArrayList;
import java.util.HashMap;

public class NamespaceBundles implements Disposable {
    private final String namespace;
    private final Bundle global;
    private final HashMap<String, Bundle> allbundles;
    private final ArrayList<Bundle> loadedBundles;

    public NamespaceBundles(String namespace, AssetManagerBaseImpl baseImpl) {
        this.namespace = namespace;
        Identifier globalName = new Identifier(namespace, "<global>");
        this.global = new Bundle(globalName, baseImpl);
        this.allbundles = new HashMap<>();
        this.loadedBundles = new ArrayList<>();
    }

    public AssetHandle<?> findAsset(String assetName) {
        for (Bundle bundle : loadedBundles) {
            AssetHandle<?> handle = bundle.findAsset(assetName);
            if (handle != null) {
                return handle;
            }
        }
        return global.findAsset(assetName);
    }

    public void insertBundle(Bundle bundle) {
        String name = bundle.getBundleName().getPath();
        allbundles.put(name, bundle);
    }

    public Bundle findBundle(String bundleName) {
        if ("global".equals(bundleName)) return global;
        return allbundles.get(bundleName);
    }

    public boolean isLoaded(Bundle bundle) {
        return loadedBundles.contains(bundle);
    }

    public void markLoaded(Bundle bundle) {
        if (!loadedBundles.contains(bundle)) {
            loadedBundles.add(bundle);
        }
    }

    public void markUnloaded(Bundle bundle) {
        loadedBundles.remove(bundle);
    }

    public String getNamespace() {
        return namespace;
    }

    public Bundle getGlobal() {
        return global;
    }

    @Override
    public void free() {
        for (Bundle loadedBundle : loadedBundles) {
            loadedBundle.unload();
        }
        global.unload();
    }
}
