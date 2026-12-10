package com.vke.core;

public class VkeProperties {
    public static final String EVENT_BUS_TRACE_LOGGER = "vke:evt-trace-logger";

    public static boolean assetsSilentLogger(Context context) {
        return context.hasProperty("vke:assets-silent-logger");
    }

    public static boolean disableChecksums(Context context) {
        return context.hasProperty("vke:disable-checksums");
    }

    public static boolean eventBusTraceLogger(Context context) {
        return context.hasProperty(EVENT_BUS_TRACE_LOGGER);
    }
}
