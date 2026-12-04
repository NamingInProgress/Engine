package com.vke.core.scene.loading;

import com.vke.api.event.EventListener;
import com.vke.api.event.SubscribeEvent;
import com.vke.api.scene.LoadingScene;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetEvents;
import com.vke.utils.types.StaticFinal;

public class ConsoleLoadingScene extends LoadingScene implements EventListener {
    private static final StaticFinal<ConsoleLoadingScene> INSTANCE = new StaticFinal<>();

    public ConsoleLoadingScene(Identifier name, Context context) {
        super(name, context);
        INSTANCE.trySet(this);
    }

    @SubscribeEvent
    public void onAssetEndLoad(AssetEvents.AssetLoaded e) {
        System.out.printf("Loaded asset %s [%d/%d] in bundle %s%n", e.handle.getMeta().getAssetName(), e.queuePosition, e.bundleLoadEvent.registeredAssets, e.bundleLoadEvent.bundleName);
    }

    @SubscribeEvent
    public void onLoadingComplete() {
        try {
            completeLoading();
        } catch (Exception e) {
            context.throwException(e, "DefaultVkeLoadingScene#onLoadingComplete");
        }
    }

    @Override
    public void onLoad() {
        context.getEngine().EVENT_BUS.register(this);
    }

    @Override
    public void onUnload() {
        context.getEngine().EVENT_BUS.remove(this);
    }

    @Override
    public void free() {

    }

    public static ConsoleLoadingScene getInstance() {
        return INSTANCE.getNullable();
    }
}
