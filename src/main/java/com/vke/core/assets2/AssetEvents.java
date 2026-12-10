package com.vke.core.assets2;

import com.vke.api.assets.AssetHandle;
import com.vke.api.event2.Event;
import com.vke.core.Identifier;

public class AssetEvents {
    public static class PreInit implements Event {
        public final AssetContext context;

        public PreInit(AssetContext context) {
            this.context = context;
        }
    }

    public static class BundleLoad implements Event {
        public final Identifier bundleName;
        public final int registeredAssets;

        public BundleLoad(Identifier bundleName, int registeredAssets) {
            this.bundleName = bundleName;
            this.registeredAssets = registeredAssets;
        }
    }

    public static class AssetLoaded implements Event {
        public final AssetHandle<?> handle;
        public final BundleLoad bundleLoadEvent;
        public final int queuePosition;

        public AssetLoaded(AssetHandle<?> handle, BundleLoad bundleLoadEvent, int queuePosition) {
            this.handle = handle;
            this.bundleLoadEvent = bundleLoadEvent;
            this.queuePosition = queuePosition;
        }
    }

    public static class BundleLoaded implements Event {
        public final Identifier bundleName;
        public final int registeredAssets;

        public BundleLoaded(Identifier bundleName, int registeredAssets) {
            this.bundleName = bundleName;
            this.registeredAssets = registeredAssets;
        }
    }

    public static class BundleUnload implements Event {
        public final Identifier bundleName;
        public final int registeredAssets;

        public BundleUnload(Identifier bundleName, int registeredAssets) {
            this.bundleName = bundleName;
            this.registeredAssets = registeredAssets;
        }
    }

    public static class AssetUnloaded implements Event {
        public final AssetHandle<?> handle;
        public final int queuePosition;

        public AssetUnloaded(AssetHandle<?> handle, int queuePosition) {
            this.handle = handle;
            this.queuePosition = queuePosition;
        }
    }

    public static class BundleUnloaded implements Event {
        public final Identifier bundleName;
        public final int registeredAssets;

        public BundleUnloaded(Identifier bundleName, int registeredAssets) {
            this.bundleName = bundleName;
            this.registeredAssets = registeredAssets;
        }
    }
}
