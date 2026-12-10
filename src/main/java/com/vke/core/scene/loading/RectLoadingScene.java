package com.vke.core.scene.loading;

import com.vke.api.event2.EventBus;
import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.api.scene.LoadingScene;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetEvents;
import com.vke.core.rendering.graph2.GraphContext;
import com.vke.core.services2.Services;

public class RectLoadingScene extends LoadingScene implements EventListener {

    private final EventBus bus;

    private float loadingProgress = 0;

    public RectLoadingScene(Identifier name, Context context) {
        super(name, context);
        bus = context.service(Services.EVENT_BUS);
    }

    @Override
    public void onLoad() throws Exception {
        bus.register(this);
    }

    @Override
    public void onUnload() throws Exception {
        bus.remove(this);
    }

    @SubscribeEvent
    public void onAssetEndLoad(AssetEvents.AssetLoaded e) {
        loadingProgress = ((float) e.queuePosition) / ((float) e.bundleLoadEvent.registeredAssets);
    }

    @Override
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
