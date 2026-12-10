package com.vke.core.scene.loading;

import com.vke.api.event2.EventBus;
import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.scene.LoadingScene;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetEvents;
import com.vke.core.services2.Services;
import com.vke.utils.types.StaticFinal;

public class ConsoleLoadingScene extends LoadingScene implements EventListener {
    private static final StaticFinal<ConsoleLoadingScene> INSTANCE = new StaticFinal<>();

    private EventBus bus;

    public ConsoleLoadingScene(Identifier name, Context context) {
        super(name, context);
        INSTANCE.trySet(this);
        bus = context.service(Services.EVENT_BUS);
    }

    @SubscribeEvent
    public void onAssetEndLoad(AssetEvents.AssetLoaded e) {
        System.out.printf("Loaded asset %s [%d/%d] in bundle %s%n", e.handle.getMeta().getAssetName(), e.queuePosition, e.bundleLoadEvent.registeredAssets, e.bundleLoadEvent.bundleName);
    }

    @Override
    public void onLoadingComplete() {
        try {
            completeLoading();
        } catch (Exception e) {
            context.throwException(e, "DefaultVkeLoadingScene#onLoadingComplete");
        }
    }

    @Override
    public void onLoad() {
        bus.register(this);
    }

    @Override
    public void onUnload() {
        bus.remove(this);
    }

    @Override
    public void free() {

    }

    public static ConsoleLoadingScene getInstance() {
        return INSTANCE.getNullable();
    }
}
