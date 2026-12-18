package com.vke.core.rendering2.vulkan;

import com.vke.api.logger.LogLevel;
import com.vke.api.rendering2.renderer.QueueType;
import com.vke.api.rendering2.renderer.data.BufferUsage;
import com.vke.api.rendering2.renderer.data.MemoryUsage;
import com.vke.api.rendering2.renderer.swapchain.VSyncMode;
import com.vke.api.rendering2.renderer.textures.ImageUsage;
import com.vke.core.Context;
import com.vke.core.VkeProperties;
import com.vke.core.rendering.vulkan.createInfos.VkPresentMode;
import com.vke.core.rendering2.vulkan.device.VulkanDeviceFeatures;
import com.vke.core.rendering2.vulkan.device.VulkanPhysicalDevice;
import com.vke.core.rendering2.vulkan.device.VulkanQueue;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import com.vke.core.rendering2.vulkan.window.VulkanSurface;
import com.vke.utils.StringUtils;
import com.vke.utils.Utils;
import com.vke.utils.console.ColorStringBuilder;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.vulkan.*;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.*;

public class VulkanUtils {
    // region Create Utils
    public static PointerBuffer getAndValidateExtensions(Context ctx, MemoryStack stack, Set<String> extensions, Set<String> layers) {
        try (MemoryStack scratch = MemoryStack.stackPush()) {
            Set<String> available = new HashSet<>();

            IntBuffer count = scratch.mallocInt(1);

            // Global extensions
            VK14.vkEnumerateInstanceExtensionProperties((ByteBuffer) null, count, null);

            VkExtensionProperties.Buffer props = VkExtensionProperties.malloc(count.get(0), scratch);

            VK14.vkEnumerateInstanceExtensionProperties((ByteBuffer) null, count, props);

            for (VkExtensionProperties prop : props) {
                available.add(prop.extensionNameString());
            }

            // Per layer extensions because vulkan thought itd be funny
            for (String layer : layers) {
                VK14.vkEnumerateInstanceExtensionProperties(scratch.UTF8(layer), count, null);

                props = VkExtensionProperties.malloc(count.get(0), scratch);

                VK14.vkEnumerateInstanceExtensionProperties(scratch.UTF8(layer), count, props);

                for (VkExtensionProperties prop : props) {
                    available.add(prop.extensionNameString());
                }
            }

            Set<String> missing = new HashSet<>(extensions);
            missing.removeAll(available);

            if (!missing.isEmpty()) {
                ctx.throwException(new IllegalStateException("Failed to find required instance extensions: " +
                                        StringUtils.joinNiceLanguage(missing.toArray(), true)),
                        "VulkanUtils");
            }
        }

        return StringUtils.wrap(stack, extensions);
    }

    public static PointerBuffer getAndValidateLayers(Context ctx, MemoryStack stack, Set<String> layers) {
        try (MemoryStack scratch = MemoryStack.stackPush()) {
            IntBuffer count = scratch.mallocInt(1);
            VK14.vkEnumerateInstanceLayerProperties(count, null);

            VkLayerProperties.Buffer props = VkLayerProperties.malloc(count.get(0), scratch);
            VK14.vkEnumerateInstanceLayerProperties(count, props);

            Set<String> missing = Utils.findMissing(layers, props,
                    (s, p) -> p.layerNameString().equals(s));

            if (!missing.isEmpty()) {
                ctx.throwException(new IllegalStateException("Failed to find required validation layer(s): " +
                        StringUtils.joinNiceLanguage(missing.toArray(), true)), "VulkanUtils");
            }
        }

        return StringUtils.wrap(stack, layers);
    }

    public static String meetsRequirements(Context ctx, VulkanPhysicalDevice device, Set<String> deviceExts) {
        VKCapabilitiesInstance c = device.getCapabilitiesInstance();
        VkQueueFamilyProperties2.Buffer queueFamilyProperties2 = device.queueFamilyBuffer;
        VkExtensionProperties.Buffer extensions = device.extensionBuffer;

        if (c.apiVersion < VK14.VK_API_VERSION_1_4) {
            return "Unsupported Vulkan API version (" + c.apiVersion + ")";
        }

        if (VkeProperties.vulkanValidationLayers(ctx)) {
            if (!c.VK_EXT_debug_utils) return "Validation Layers property is enabled, but the VK_EXT_debug_utils extension was not found";
        }

        int availableQueueTypes = 0;
        for (VkQueueFamilyProperties2 vkqfp2 : queueFamilyProperties2) {
            availableQueueTypes |= vkqfp2.queueFamilyProperties().queueFlags();
        }

        int req = VulkanUtils.ensureValidQueueFamilyBits(ctx);
        int missing = req & (~availableQueueTypes);

        if (missing != 0) {
            return "Device is missing required queue family type(s): " + VulkanUtils.queueFlagsToString(missing);
        }

        Set<String> missingExt = Utils.findMissing(deviceExts, extensions,
                (s, p) -> p.extensionNameString().equals(s));

        if (!missingExt.isEmpty()) {
            return "Failed to find required device extension(s): " +
                    StringUtils.joinNiceLanguage(missingExt.toArray(), true);
        }

        VulkanDeviceFeatures requiredFeatures = VulkanUtils.ensureValidDeviceFeatures(ctx);
        if (!requiredFeatures.supports(device)) {
            return "Device does not support required features.";
        }

        return null;
    }


    public static long scoreDevice(VulkanPhysicalDevice device) {
        VkPhysicalDeviceProperties properties = device.props;
        VkPhysicalDeviceMemoryProperties memoryProperties = device.memoryProps;

        long score = 0;

        switch (properties.deviceType()) {
            case VK14.VK_PHYSICAL_DEVICE_TYPE_DISCRETE_GPU ->
                    score += 2_000;

            case VK14.VK_PHYSICAL_DEVICE_TYPE_INTEGRATED_GPU ->
                    score += 750;

            case VK14.VK_PHYSICAL_DEVICE_TYPE_VIRTUAL_GPU ->
                    score += 250;

            default -> score += 1_000;
        }

        long deviceLocalMemory = 0;

        for (int i = 0; i < memoryProperties.memoryHeapCount(); i++) {
            VkMemoryHeap heap = memoryProperties.memoryHeaps(i);

            if ((heap.flags() & VK10.VK_MEMORY_HEAP_DEVICE_LOCAL_BIT) != 0) {
                deviceLocalMemory += heap.size();
            }
        }

        long gib = 1024L * 1024 * 1024;
        score += Math.min(deviceLocalMemory / gib, 4) * 100;

        VkQueueFamilyProperties2.Buffer queueFamilies = device.queueFamilyBuffer;

        for (VkQueueFamilyProperties2 family : queueFamilies) {
            int flags = family.queueFamilyProperties().queueFlags();

            if ((flags & VK14.VK_QUEUE_COMPUTE_BIT) != 0 &&
                    (flags & VK14.VK_QUEUE_GRAPHICS_BIT) == 0) {
                score += 300;
            }

            if ((flags & VK14.VK_QUEUE_TRANSFER_BIT) != 0 &&
                    (flags & (VK14.VK_QUEUE_GRAPHICS_BIT |
                            VK14.VK_QUEUE_COMPUTE_BIT)) == 0) {
                score += 300;
            }
        }

        score += Math.min(properties.limits().maxImageDimension2D() / 4096, 4) * 25;
        score += properties.limits().maxColorAttachments() * 5L;
        score += properties.limits().maxBoundDescriptorSets() * 10L;
        score += properties.limits().maxPushConstantsSize();

        return score;
    }

    // endregion

    public static LogLevel fromVkMessageSeverity(int sev) {
        return switch (sev) {
            case EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_VERBOSE_BIT_EXT -> LogLevel.TRACE;
            case EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_INFO_BIT_EXT -> LogLevel.INFO;
            case EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_WARNING_BIT_EXT -> LogLevel.WARN;
            case EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_ERROR_BIT_EXT -> LogLevel.ERROR;
            default -> throw new IllegalStateException("Unexpected vk severity value: " + sev);
        };
    }

    public static String getDebugMessageType(int type) {
        ColorStringBuilder text = new ColorStringBuilder("[");

        return switch (type) {
            case EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_TYPE_GENERAL_BIT_EXT -> text.cyan("GENERAL").reset("]").toString();
            case EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_TYPE_VALIDATION_BIT_EXT -> text.cyan("VALIDATION").reset("]").toString();
            case EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_TYPE_PERFORMANCE_BIT_EXT -> text.cyan("PERFORMANCE").reset("]").toString();
            default -> text.cyan("COMBINED").reset("]").toString();
        };
    }

    public static int ensureValidQueueFamilyBits(Context ctx) {
        int required = VulkanRenderDevice.REQUIRED_QUEUE_FAMILY_BITS;
        Object reqQueueFamilyBits = ctx.getProperty(VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS);
        if (reqQueueFamilyBits == null) {
            ctx.setProperty(VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS, required);
            return required;
        }

        if (reqQueueFamilyBits instanceof Integer i) {
            int missing = required & (~i);

            if (missing != 0) {
                VulkanRenderer.LOGGER.warn("VKE property %s is missing VKE required queue family bits. The bits will be merged", VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS);
                i |= required;
                ctx.setProperty(VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS, i);
            }

            if (i != required) {
                VulkanRenderer.LOGGER.info("Using additional required queue family bits. This may exclude certain GPUs from being chosen");
            }
        } else {
            VulkanRenderer.LOGGER.warn("VKE Property %s was set to an incorrect type (%s) and will be reset", VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS, reqQueueFamilyBits.getClass().getSimpleName());
            ctx.setProperty(VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS, required);
        }

        return ctx.getProperty(VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS);
    }

    public static String queueFlagsToString(int flags) {
        ArrayList<String> names = new ArrayList<>();

        if ((flags & VK14.VK_QUEUE_GRAPHICS_BIT) != 0)
            names.add("GRAPHICS");

        if ((flags & VK14.VK_QUEUE_COMPUTE_BIT) != 0)
            names.add("COMPUTE");

        if ((flags & VK14.VK_QUEUE_TRANSFER_BIT) != 0)
            names.add("TRANSFER");

        if ((flags & VK14.VK_QUEUE_SPARSE_BINDING_BIT) != 0)
            names.add("SPARSE_BINDING");

        if ((flags & VK14.VK_QUEUE_PROTECTED_BIT) != 0)
            names.add("PROTECTED");

        if ((flags & KHRVideoDecodeQueue.VK_QUEUE_VIDEO_DECODE_BIT_KHR) != 0)
            names.add("VIDEO_DECODE");

        if ((flags & KHRVideoEncodeQueue.VK_QUEUE_VIDEO_ENCODE_BIT_KHR) != 0)
            names.add("VIDEO_ENCODE");

        if ((flags & NVOpticalFlow.VK_QUEUE_OPTICAL_FLOW_BIT_NV) != 0)
            names.add("OPTICAL_FLOW");

        return StringUtils.joinNiceLanguage(names.toArray(), true);
    }

    public static Set<QueueType> getAvailableQueues(int flags) {
        Set<QueueType> types = Collections.newSetFromMap(new EnumMap<>(QueueType.class));
        for (QueueType value : QueueType.values()) {
            if ((flags & VulkanUtils.queueTypeToVk(value)) != 0) types.add(value);
        }
        return types;
    }

    public static VulkanDeviceFeatures ensureValidDeviceFeatures(Context ctx) {
        Object a = ctx.getProperty(VkeProperties.VULKAN_REQUIRED_DEVICE_FEATURES);
        VulkanDeviceFeatures required = VulkanDeviceFeatures.getInstance(ctx);
        required.setup();

        if (a == null) {
            ctx.setProperty(VkeProperties.VULKAN_REQUIRED_DEVICE_FEATURES, required);
            return required;
        }

        if (!(a instanceof VulkanDeviceFeatures)) {
            VulkanRenderer.LOGGER.warn("VKE Property %s was set to an incorrect type (%s) and will be reset",
                    VkeProperties.VULKAN_REQUIRED_DEVICE_FEATURES, a.getClass().getSimpleName());
            ctx.setProperty(VkeProperties.VULKAN_REQUIRED_DEVICE_FEATURES, required);
            return required;
        }

        return required;
    }

    public static int scoreQueueFamily(Set<QueueType> availableTypes, QueueType requested, int queueCount) {
        return switch (requested) {
            case Graphics -> {
                int score = 0;
                if (!availableTypes.contains(QueueType.Compute))
                    score += 100;

                score += queueCount * 5;
                yield score;
            }
            case Compute -> {
                int score = 0;
                if (!availableTypes.contains(QueueType.Graphics))
                    score += 500;

                score += queueCount * 5;
                yield score;
            }
            case Transfer -> {
                int score = 0;
                if (!availableTypes.contains(QueueType.Compute))
                    score += 250;
                if (!availableTypes.contains(QueueType.Graphics))
                    score += 250;

                score += queueCount * 5;
                yield score;
            }
            default -> 0;
        };
    }

    public static int queueTypeToVk(QueueType qt) {
        return switch (qt) {
            case Graphics -> VK14.VK_QUEUE_GRAPHICS_BIT;
            case Compute -> VK14.VK_QUEUE_COMPUTE_BIT;
            case Transfer -> VK14.VK_QUEUE_TRANSFER_BIT;
            case SparseBinding -> VK14.VK_QUEUE_SPARSE_BINDING_BIT;
            case VideoDecode -> KHRVideoDecodeQueue.VK_QUEUE_VIDEO_DECODE_BIT_KHR;
            case VideoEncode -> KHRVideoEncodeQueue.VK_QUEUE_VIDEO_ENCODE_BIT_KHR;
            case OpticalFlowNV -> NVOpticalFlow.VK_QUEUE_OPTICAL_FLOW_BIT_NV;
        };
    }

    public static int getMemoryUsageFlags(EnumSet<MemoryUsage> usage) {
        int flags = 0;
        for (MemoryUsage memoryUsage : usage) {
            flags |= memoryUsageToVk(memoryUsage);
        }
        return flags;
    }

    public static int memoryUsageToVk(MemoryUsage usage) {
        return switch (usage) {
            case Unknown -> Vma.VMA_MEMORY_USAGE_UNKNOWN;
            case GpuOnly -> Vma.VMA_MEMORY_USAGE_GPU_ONLY;
            case CpuOnly -> Vma.VMA_MEMORY_USAGE_CPU_ONLY;
            case CpuToGpu -> Vma.VMA_MEMORY_USAGE_CPU_TO_GPU;
            case GpuToCpu -> Vma.VMA_MEMORY_USAGE_GPU_TO_CPU;
            case GpuLazilyAllocated -> Vma.VMA_MEMORY_USAGE_GPU_LAZILY_ALLOCATED;
            case Auto -> Vma.VMA_MEMORY_USAGE_AUTO;
            case AutoPreferDevice -> Vma.VMA_MEMORY_USAGE_AUTO_PREFER_DEVICE;
            case AutoPreferHost -> Vma.VMA_MEMORY_USAGE_AUTO_PREFER_HOST;
        };
    }

    public static int getBufferUsageFlags(EnumSet<BufferUsage> usage) {
        int flags = 0;
        for (BufferUsage bufferUsage : usage) {
            flags |= bufferUsageToVk(bufferUsage);
        }
        return flags;
    }

    public static int bufferUsageToVk(BufferUsage usage) {
        return switch (usage) {
            case TransferSrc -> VK14.VK_BUFFER_USAGE_TRANSFER_SRC_BIT;
            case TransferDst -> VK14.VK_BUFFER_USAGE_TRANSFER_DST_BIT;
            case UniformTexel -> VK14.VK_BUFFER_USAGE_UNIFORM_TEXEL_BUFFER_BIT;
            case StorageTexel -> VK14.VK_BUFFER_USAGE_STORAGE_TEXEL_BUFFER_BIT;
            case UBO -> VK14.VK_BUFFER_USAGE_UNIFORM_BUFFER_BIT;
            case SSBO -> VK14.VK_BUFFER_USAGE_STORAGE_BUFFER_BIT;
            case IBO -> VK14.VK_BUFFER_USAGE_INDEX_BUFFER_BIT;
            case VBO -> VK14.VK_BUFFER_USAGE_VERTEX_BUFFER_BIT;
            case Indirect -> VK14.VK_BUFFER_USAGE_INDIRECT_BUFFER_BIT;
            case DeviceAddress -> VK14.VK_BUFFER_USAGE_SHADER_DEVICE_ADDRESS_BIT;
        };
    }

    public static int vmaFlagsFromMemoryUsage(EnumSet<MemoryUsage> usages) {
        int flags = 0;
        for (MemoryUsage usage : usages) {
            flags |= switch (usage) {
                case CpuOnly, GpuToCpu-> Vma.VMA_ALLOCATION_CREATE_HOST_ACCESS_RANDOM_BIT;
                case CpuToGpu -> Vma.VMA_ALLOCATION_CREATE_HOST_ACCESS_SEQUENTIAL_WRITE_BIT;
                default -> 0;
            };
        }
        return flags;
    }

    public static void debugName(VulkanRenderSystem sys, String name, long vk, int objectType) {
        VulkanRenderDevice dev = sys.device();
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkDebugUtilsObjectNameInfoEXT info = VkDebugUtilsObjectNameInfoEXT.calloc(stack)
                    .sType$Default()
                    .objectType(objectType)
                    .objectHandle(vk)
                    .pObjectName(stack.UTF8(name));

            dev.checkVk(
                    EXTDebugUtils.vkSetDebugUtilsObjectNameEXT(dev.getLogicalDevice().getDevice(), info),
                    new IllegalStateException("Failed to name object " + objectType),
                    "VulkanUtils"
            );
        }
    }

    private static int resetAndGetFIF(Context ctx) {
        ctx.setProperty(VkeProperties.VULKAN_FRAMES_IN_FLIGHT, 3);
        return ctx.getProperty(VkeProperties.VULKAN_FRAMES_IN_FLIGHT);
    }

    public static int ensureValidFrameInFlightCount(Context ctx) {
        Object obj = ctx.getProperty(VkeProperties.VULKAN_FRAMES_IN_FLIGHT);
        if (obj == null) {
            return resetAndGetFIF(ctx);
        }

        if (obj instanceof Integer i) {
            if (i < 0 || i >= 5) {
                VulkanRenderer.LOGGER.warn("VKE property %s was set to an invalid value (%d). It will be reset to the default (3)",
                        VkeProperties.VULKAN_FRAMES_IN_FLIGHT, i);
                return resetAndGetFIF(ctx);
            }

            if (i != 3) {
                VulkanRenderer.LOGGER.info("Using custom number of frames in flight (%d)", i);
            }

            return i;
        } else {
            VulkanRenderer.LOGGER.warn("VKE Property %s was set to an incorrect type (%s) and will be reset", VkeProperties.VULKAN_FRAMES_IN_FLIGHT, obj.getClass().getSimpleName());
            return resetAndGetFIF(ctx);
        }
    }

    public static VkSurfaceFormatKHR chooseFormat(VkSurfaceFormatKHR.Buffer formats) {
        for (VkSurfaceFormatKHR format : formats) {
            if (format.format() == VK14.VK_FORMAT_B8G8R8A8_SRGB && format.colorSpace() == KHRSurface.VK_COLOR_SPACE_SRGB_NONLINEAR_KHR) return format;
        }

        VulkanRenderer.LOGGER.warn("Could not find BGRA8 and SRGB format for swapchain. If the program crashes please include this message");
        return formats.get(0);
    }

    public static int vsyncModeToVk(VSyncMode mode) {
        return switch (mode) {
            case Off -> VkPresentMode.VK_PRESENT_MODE_IMMEDIATE_KHR;
            case On -> VkPresentMode.VK_PRESENT_MODE_FIFO_KHR;
            case Adaptive -> VkPresentMode.VK_PRESENT_MODE_FIFO_RELAXED_KHR;
            case TripleBuffering -> VkPresentMode.VK_PRESENT_MODE_MAILBOX_KHR;
        };
    }

    public static VSyncMode choosePresentMode(IntBuffer pModes, VSyncMode vsync) {
        int[] modes = Utils.acquireIntArrayFromBuffer(pModes);

        if (vsync == VSyncMode.On) {
            return vsync;
        }

        if (vsync == VSyncMode.Off) {
            if (Utils.intsContain(modes, vsyncModeToVk(vsync))) {
                return vsync;
            }
        }

        if (vsync == VSyncMode.Adaptive) {
            if (Utils.intsContain(modes, vsyncModeToVk(vsync))) {
                return vsync;
            }
        }

        if (vsync == VSyncMode.TripleBuffering) {
            if (Utils.intsContain(modes, vsyncModeToVk(vsync))) {
                return vsync;
            }
        }

        return VSyncMode.On;
    }

    public static void clampExtent(VkExtent2D src, VkExtent2D min, VkExtent2D max) {
        src.width(Math.clamp(src.width(), min.width(), max.width()));
        src.height(Math.clamp(src.height(), min.height(), max.height()));
    }

    public static void chooseSwapchainExtent(VkExtent2D extent, VkSurfaceCapabilitiesKHR caps, VulkanSurface surface) {
        VkExtent2D current = caps.currentExtent();
        if (current.width() != -1 && current.height() != -1) {
            extent.set(caps.currentExtent());
            return;
        }

        extent.set(surface.window().getFbWidth(), surface.window().getFbHeight());
        clampExtent(extent, caps.minImageExtent(), caps.maxImageExtent());
    }

    public static int chooseImageCount(VkSurfaceCapabilitiesKHR caps) {
        int min = caps.minImageCount();
        int max = caps.maxImageCount();

        int desired = min + 1;

        if (max > 0) {
            desired = Math.min(desired, max);
        }

        return desired;
    }

    public static boolean isPresentSupported(int[] pOut, VkPhysicalDevice dev, VulkanQueue queue, long surface) {
        KHRSurface.vkGetPhysicalDeviceSurfaceSupportKHR(dev, queue.getFamilyIndex(), surface, pOut);
        return pOut[0] == 1;
    }

    public static int getImageUsageFlags(EnumSet<ImageUsage> usage) {
        int flags = 0;
        for (ImageUsage imageUsage : usage) {
            flags |= imageUsageToVk(imageUsage);
        }
        return flags;
    }

    public static int imageUsageToVk(ImageUsage usage) {
        return switch (usage) {
            case TransferSrc -> VK14.VK_IMAGE_USAGE_TRANSFER_SRC_BIT;
            case TransferDst -> VK14.VK_IMAGE_USAGE_TRANSFER_DST_BIT;
            case Sampled -> VK14.VK_IMAGE_USAGE_SAMPLED_BIT;
            case Storage -> VK14.VK_IMAGE_USAGE_STORAGE_BIT;
            case ColorAttachment -> VK14.VK_IMAGE_USAGE_COLOR_ATTACHMENT_BIT;
            case DepthStencilAttachment -> VK14.VK_IMAGE_USAGE_DEPTH_STENCIL_ATTACHMENT_BIT;
            case TransientAttachment -> VK14.VK_IMAGE_USAGE_TRANSIENT_ATTACHMENT_BIT;
            case InputAttachment -> VK14.VK_IMAGE_USAGE_INPUT_ATTACHMENT_BIT;
        };
    }
}
