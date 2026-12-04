package com.vke.core.scene.loading;

import com.vke.api.event.EventListener;
import com.vke.api.event.SubscribeEvent;
import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.api.scene.LoadingScene;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetEvents;
import com.vke.core.rendering.graph2.GraphContext;
import com.vke.core.services2.Services;

public class RectLoadingScene extends LoadingScene implements EventListener {

    private float loadingProgress = 0;

    public RectLoadingScene(Identifier name, Context context) {
        super(name, context);
    }

    @Override
    public void onLoad() throws Exception {
        context.getEngine().EVENT_BUS.register(this);
    }

    @Override
    public void onUnload() throws Exception {
        context.getEngine().EVENT_BUS.remove(this);
    }

    @SubscribeEvent
    public void onAssetEndLoad(AssetEvents.AssetLoaded e) {
        loadingProgress = ((float) e.queuePosition) / ((float) e.bundleLoadEvent.registeredAssets);
    }

    @SubscribeEvent
    public void onLoadingComplete() {
        try {
            completeLoading();
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onPrepareRendering(GraphContext context) {
        context.put("state", loadingProgress);
    }

    @Override
    public void free() {
    }


}
