package com.vke.core.assets2.service;

import com.vke.api.app.Scoped;
import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.BundleExchange;
import com.vke.api.event2.Event;
import com.vke.api.event2.EventBus;
import com.vke.api.services2.ScopedServiceImpl;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.VKEngine;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.AssetEvents;
import com.vke.core.assets2.AssetfileExecutor;
import com.vke.core.assets2.Assets;
import com.vke.core.assets2.assetfile.function.builtin.__BuiltinFunctions;
import com.vke.core.assets2.assetfile.stage.builtin.__BuiltinStages;
import com.vke.core.assets2.bundle.Bundle;
import com.vke.core.assets2.bundle.BundleCollector;
import com.vke.core.assets2.bundle.NamespaceBundles;
import com.vke.core.assets2.bundle.VkeBundleExchange;
import com.vke.core.assets2.convert.builtin.__BuiltinConverters;
import com.vke.core.assets2.inplace.VkeInPlaceAssets;
import com.vke.core.services2.Services;
import com.vke.core.thread.TaskProcessor;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.*;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicInteger;

public class AssetManagerBaseImpl extends ScopedServiceImpl<AssetManagerScopedImpl> implements AssetManager {
    private EventBus ev;
    private AssetContext context;
    private Scoped<NamespaceBundles> bundles;
    private Scoped<AssetfileExecutor> assetfiles;
    private TaskProcessor assetThread;

    public AssetManagerBaseImpl(VKEngine engine) {
        super(Services.ASSET_MANAGER, engine);
    }

    @Override
    protected void onInitialize() {
        this.ev = engine.service(Services.EVENT_BUS);
        this.context = new AssetContext(engine);

        Assets.setupLogger(context);

        VkeInPlaceAssets.register(context);
        __BuiltinFunctions.register(context);
        __BuiltinStages.register(context);
        __BuiltinConverters.register(context);

        this.bundles = new Scoped<>(namespace -> new NamespaceBundles(namespace, this));
        this.assetfiles = new Scoped<>(namespace -> new AssetfileExecutor(namespace, context));

        this.assetThread = new TaskProcessor(engine, "AssetThread");

        ev.fire(new AssetEvents.PreInit(context));

        BundleCollector collector = new BundleCollector(context, this);
        try {
            collector.collectBundles(bundles);
        } catch (IOException e) {
            engine.throwException(e, "collecting bundles for asset manager");
        }

        //DO NOT MOVE OR REMOVE, we have to init the renderer at least here so it can load its shaders beforehand
        context.service(Services.RENDERER);

        CountDownLatch latch = new CountDownLatch(1);
        for (NamespaceBundles nsBundles : bundles.all()) {
            nsBundles.getGlobal().preload(context, latch::countDown);
        }
        try {
            latch.await();
        } catch (Exception ignore) {
            //i dont give even a singular shit here LOL
        }
    }

    @Override
    @SuppressWarnings("unchecked")
    public <T> AssetHandle<T> getAsset(Identifier name) {
        NamespaceBundles bs = bundles.lowkForNamespace(name.getNamespace());
        if (bs != null) {
            return (AssetHandle<T>) bs.findAsset(name.getPath());
        }
        return null;
    }

    @Override
    public <T> AssetHandle<T> getAsset(String name) {
        return getAsset(engine.id(name));
    }

    @Override
    public BundleExchange beginBundleExchange() {
        return new VkeBundleExchange(this);
    }

    @Override
    public List<String> dependencies() {
        return List.of();
    }

    @Override
    public void free() {
        assetThread.free();
        for (NamespaceBundles bs : bundles.all()) {
            bs.free();
        }
    }

    public TaskProcessor getAssetThread() {
        return assetThread;
    }

    public AssetfileExecutor getAssetfile(String namespace) throws IOException {
        return assetfiles.forNamespace(namespace);
    }

    public void commitExchange(List<Identifier> load, List<Identifier> unload, @Nullable Runnable onLoadingComplete) throws IOException {
        Set<Bundle> desiredToLoad = resolveBundles(load);
        Set<Bundle> requestedToUnload = resolveBundles(unload);

        Map<NamespaceBundles, Set<Bundle>> loadsByNamespace = groupByNamespace(desiredToLoad);
        Map<NamespaceBundles, Set<Bundle>> unloadsByNamespace = groupByNamespace(requestedToUnload);

        Set<NamespaceBundles> allNamespaces = new HashSet<>();
        allNamespaces.addAll(loadsByNamespace.keySet());
        allNamespaces.addAll(unloadsByNamespace.keySet());

        AtomicInteger bundlesFinished = new AtomicInteger(0);


        for (NamespaceBundles nsBundles : allNamespaces) {
            Set<Bundle> nsLoad = loadsByNamespace.getOrDefault(nsBundles, Set.of());
            Set<Bundle> nsUnload = unloadsByNamespace.getOrDefault(nsBundles, Set.of());

            for (Bundle bundle : nsUnload) {
                if (!nsLoad.contains(bundle) && nsBundles.isLoaded(bundle)) {
                    bundle.unload();
                    nsBundles.markUnloaded(bundle);
                }
            }

            for (Bundle bundle : nsLoad) {
                if (!nsBundles.isLoaded(bundle)) {
                    bundle.preload(context, () -> {
                        if(bundlesFinished.incrementAndGet() >= nsLoad.size()) {
                            if (onLoadingComplete != null) {
                                onLoadingComplete.run();
                            }
                        }
                    });
                    nsBundles.markLoaded(bundle);
                }
            }
        }
    }

    private Set<Bundle> resolveBundles(List<Identifier> idents) throws IOException {
        Set<Bundle> resolved = new LinkedHashSet<>();
        for (Identifier ident : idents) {
            NamespaceBundles nsBundles = bundles.lowkForNamespace(ident.getNamespace());
            if (nsBundles == null) {
                throw new IOException("The namespace of bundle '" + ident + "' was not registered inside the asset manager.");
            }
            Bundle bundle = nsBundles.findBundle(ident.getPath());
            if (bundle == null) {
                throw new IOException("Bundle '" + ident + "' was not found in namespace '" + ident.getNamespace() + "'.");
            }
            resolved.add(bundle);
        }
        return resolved;
    }

    private Map<NamespaceBundles, Set<Bundle>> groupByNamespace(Set<Bundle> targetBundles) {
        Map<NamespaceBundles, Set<Bundle>> grouped = new HashMap<>();
        for (Bundle bundle : targetBundles) {
            NamespaceBundles nsBundles = bundles.lowkForNamespace(bundle.getNamespace());
            grouped.computeIfAbsent(nsBundles, _ -> new LinkedHashSet<>()).add(bundle);
        }
        return grouped;
    }

    public void fireEvent(Event event) {
        ev.fire(event);
    }

    @Override
    protected AssetManagerScopedImpl createScoped(Context context) {
        return new AssetManagerScopedImpl(context, this);
    }
}
