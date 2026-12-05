package com.vke.core.assets2.bundle;

import com.vke.api.assets.BundleExchange;
import com.vke.core.Identifier;
import com.vke.core.assets2.service.AssetManagerBaseImpl;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public class VkeBundleExchange implements BundleExchange {
    private final List<Identifier> load = new ArrayList<>();
    private final List<Identifier> unload = new ArrayList<>();
    private final AssetManagerBaseImpl manager;
    private Runnable onLoadingComplete;

    public VkeBundleExchange(AssetManagerBaseImpl manager) {
        this.manager = manager;
    }

    @Override
    public void load(Identifier bundle) {
        load.add(bundle);
    }

    @Override
    public void loadAll(Collection<Identifier> bundles) {
        load.addAll(bundles);
    }

    @Override
    public void forceUnload(Identifier bundle) {
        unload.add(bundle);
    }

    @Override
    public void forceUnload(Collection<Identifier> bundles) {
        unload.addAll(bundles);
    }

    @Override
    public void commit() throws IOException {
        manager.commitExchange(load, unload, onLoadingComplete);
    }

    @Override
    public void setOnCompleteCallback(Runnable onLoadingComplete) {
        this.onLoadingComplete = onLoadingComplete;
    }
}
