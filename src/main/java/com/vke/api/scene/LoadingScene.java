package com.vke.api.scene;

import com.vke.api.assets.BundleExchange;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.assets2.service.AssetManager;
import com.vke.core.scene.loading.ConsoleLoadingScene;
import com.vke.core.services2.Services;
import com.vke.utils.functionalinterface.FaultyRunnable;

public abstract class LoadingScene extends Scene {
    protected final AssetManager assetManager;
    private FaultyRunnable onComplete;

    public LoadingScene(Identifier name, Context context) {
        super(name, context);
        this.assetManager = context.service(Services.ASSET_MANAGER);
    }

    public static LoadingScene defaultVke() {
        return ConsoleLoadingScene.getInstance();
    }

    @Override
    public final LoadingScene getLoadingScene() {
        throw new UnsupportedOperationException("LoadingScenes cannot have a loading scene lol!");
    }

    @Override
    public final void setLoadingScene(LoadingScene loadingScene) {
        throw new UnsupportedOperationException("LoadingScenes cannot have a loading scene lol!");
    }

    public void loadBundles(java.util.List<Identifier> bundleNames, FaultyRunnable onComplete) throws Exception {
        onLoad();
        this.onComplete = onComplete;
        BundleExchange exchange = assetManager.beginBundleExchange();
        exchange.loadAll(bundleNames);
        exchange.setOnCompleteCallback(this::onLoadingComplete);
        exchange.commit();
    }

    public abstract void onLoadingComplete();

    protected void completeLoading() throws Exception {
        onUnload();
        if (onComplete != null) onComplete.run();
    }
}
