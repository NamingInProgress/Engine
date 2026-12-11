package com.vke.core;

public class VkeProperties {

    public static final String WM_TRACE_LOGGER = "vke:wm-trace-logger";

    public static final String DISABLE_CHECKSUMS = "vke:disable-checksums";
    public static final String ASSETS_TRACE_LOGGER = "vke:assets-trace-logger";

    public static final String EVENT_BUS_TRACE_LOGGER = "vke:evt-trace-logger";

    public static final String VULKAN_TRACE_LOGGER = "vke:vulkan-trace-logger";
    public static final String VULKAN_VALIDATION_LAYERS = "vke:vulkan-validation-layers";

    public static boolean assetsTraceLogger(Context context) {
        return context.hasProperty(ASSETS_TRACE_LOGGER);
    }

    public static boolean disableChecksums(Context context) {
        return context.hasProperty(DISABLE_CHECKSUMS);
    }


    public static boolean wmTraceLogger(Context context) {
        return context.hasProperty(WM_TRACE_LOGGER);
    }


    public static boolean eventBusTraceLogger(Context context) {
        return context.hasProperty(EVENT_BUS_TRACE_LOGGER);
    }


    // region Vulkan
    public static boolean vulkanTraceLogger(Context context) {
        return context.hasProperty(VULKAN_TRACE_LOGGER);
    }

    public static boolean vulkanValidationLayers(Context context) {
        return context.hasProperty(VULKAN_VALIDATION_LAYERS);
    }
    // endregion
}
