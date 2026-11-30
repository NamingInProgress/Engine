package com.vke.core.assets2;

import com.vke.api.assets.AssetHandle;
import com.vke.api.event.Event;
import com.vke.core.Identifier;

public class AssetEvents {
    public static class PreInit extends Event {
        public final AssetContext context;

        public PreInit(AssetContext context) {
            this.context = context;
        }
    }

    public static class BundleLoad extends Event {
        public final Identifier bundleName;
        public final int registeredAssets;

        public BundleLoad(Identifier bundleName, int registeredAssets) {
            this.bundleName = bundleName;
            this.registeredAssets = registeredAssets;
        }
    }

    public static class AssetLoaded extends Event {
        public final AssetHandle<?> handle;
        public final Identifier assetName;
        public final String namespace;
        public final BundleLoad bundleLoadEvent;
        public final int queuePosition;

        public AssetLoaded(AssetHandle<?> handle, Identifier assetName, String namespace, BundleLoad bundleLoadEvent, int queuePosition) {
            this.handle = handle;
            this.assetName = assetName;
            this.namespace = namespace;
            this.bundleLoadEvent = bundleLoadEvent;
            this.queuePosition = queuePosition;
        }
    }

    public static class BundleLoaded extends Event {
        public final Identifier bundleName;
        public final int registeredAssets;

        public BundleLoaded(Identifier bundleName, int registeredAssets) {
            this.bundleName = bundleName;
            this.registeredAssets = registeredAssets;
        }
    }

    public static class BundleUnload extends Event {
        public final Identifier bundleName;
        public final int registeredAssets;

        public BundleUnload(Identifier bundleName, int registeredAssets) {
            this.bundleName = bundleName;
            this.registeredAssets = registeredAssets;
        }
    }

    public static class AssetUnloaded extends Event {
        public final AssetHandle<?> handle;
        public final Identifier assetName;
        public final String namespace;
        public final BundleUnload bundleUnloadEvent;
        public final int queuePosition;

        public AssetUnloaded(AssetHandle<?> handle, Identifier assetName, String namespace, BundleUnload bundleUnloadEvent, int queuePosition) {
            this.handle = handle;
            this.assetName = assetName;
            this.namespace = namespace;
            this.bundleUnloadEvent = bundleUnloadEvent;
            this.queuePosition = queuePosition;
        }
    }

    public static class BundleUnloaded extends Event {
        public final Identifier bundleName;
        public final int registeredAssets;

        public BundleUnloaded(Identifier bundleName, int registeredAssets) {
            this.bundleName = bundleName;
            this.registeredAssets = registeredAssets;
        }
    }
}
