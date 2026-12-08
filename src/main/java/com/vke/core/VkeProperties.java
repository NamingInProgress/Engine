package com.vke.core;

public class VkeProperties {
    public static boolean assetsSilentLogger(Context context) {
        return context.hasProperty("vke:assets-silent-logger");
    }

    public static boolean disableChecksums(Context context) {
        return context.hasProperty("vke:disable-checksums");
    }
}
