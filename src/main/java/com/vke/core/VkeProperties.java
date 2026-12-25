package com.vke.core;

import com.vke.api.logger.Logger;
import com.vke.core.logger.LoggerFactory;

public class VkeProperties {

    public static final Logger LOGGER = LoggerFactory.get("VkeProperties");

    public static final String WM_TRACE_LOGGER = "vke:wm-trace-logger";

    public static final String DISABLE_CHECKSUMS = "vke:disable-checksums";
    public static final String ASSETS_TRACE_LOGGER = "vke:assets-trace-logger";

    public static final String EVENT_BUS_TRACE_LOGGER = "vke:evt-trace-logger";

    public static final String ENGINE_SHUTDOWN_POLICY = "vke:engine-shutdown-policy";
    public static final String ENGINE_FRAMES_IN_FLIGHT = "vke:engine-frame-in-flight-count";

    public static final String VULKAN_TRACE_LOGGER = "vke:vulkan-trace-logger";
    public static final String VULKAN_REQUIRED_QUEUE_FAMILY_BITS = "vke:vulkan-required-queue-family-bits";
    public static final String VULKAN_REQUIRED_DEVICE_FEATURES = "vke:vulkan-required-device-features";
    public static final String VULKAN_VALIDATION_LAYERS = "vke:vulkan-validation-layers";
    public static final String VULKAN_VALIDATION_SYNCHRONIZATION = "vke:vulkan-validation-synchronization";
    public static final String VULKAN_VALIDATION_BEST_PRACTICES = "vke:vulkan-validation-best-practices";
    public static final String VULKAN_VALIDATION_GPU_ASSISTED = "vke:vulkan-validation-gpu-assisted";
    public static final String VULKAN_VALIDATION_DEBUG_PRINTF = "vke:vulkan-validation-debug-printf";
    public static final String VULKAN_NAME_OBJECTS = "vke:vulkan-name-objects";

    public static final String USE_EXPERIMENTAL_VULKAN_2 = "vke:use-experimental-vulkan-2";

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

    public static boolean vulkanValidationSynchronization(Context context) {
        return context.hasProperty(VULKAN_VALIDATION_SYNCHRONIZATION);
    }

    public static boolean vulkanValidationBestPractices(Context context) {
        return context.hasProperty(VULKAN_VALIDATION_BEST_PRACTICES);
    }

    public static boolean vulkanValidationGpuAssisted(Context context) {
        return context.hasProperty(VULKAN_VALIDATION_GPU_ASSISTED);
    }

    public static boolean vulkanValidationDebugPrintf(Context context) {
        return context.hasProperty(VULKAN_VALIDATION_DEBUG_PRINTF);
    }

    public static boolean useExperimentalVulkan2(Context context) {
        return context.hasProperty(USE_EXPERIMENTAL_VULKAN_2);
    }

    public static boolean vulkanNameObjects(Context context) {
        return vulkanValidationLayers(context) && context.hasProperty(VULKAN_NAME_OBJECTS);
    }

    // endregion
}
