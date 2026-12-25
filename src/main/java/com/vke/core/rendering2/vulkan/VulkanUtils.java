package com.vke.core.rendering2.vulkan;

import com.vke.api.logger.LogLevel;
import com.vke.api.rendering2.renderer.Format;
import com.vke.api.rendering2.renderer.QueueType;
import com.vke.api.rendering2.renderer.commands.CommandBufferLevel;
import com.vke.api.rendering2.renderer.data.BufferUsage;
import com.vke.api.rendering2.renderer.data.MemoryUsage;
import com.vke.api.rendering2.renderer.swapchain.VSyncMode;
import com.vke.api.rendering2.renderer.sync.AccessType;
import com.vke.api.rendering2.renderer.sync.PipelineStage;
import com.vke.api.rendering2.renderer.textures.*;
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

        int req = ctx.getProperty(VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS);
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

        VulkanDeviceFeatures requiredFeatures = ctx.getProperty(VkeProperties.VULKAN_REQUIRED_DEVICE_FEATURES);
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

    public static int getVmaMemoryUsageFlags(EnumSet<MemoryUsage> usages) {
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

    public static EnumSet<ImageAspect> aspectFromFormat(Format format) {
        if (!format.isDepth() && !format.isStencil()) {
            return EnumSet.of(ImageAspect.Color);
        } else if (format.isDepth()) {
            EnumSet<ImageAspect> aspect = EnumSet.of(ImageAspect.Depth);
            if (format.isStencil()) {
                aspect.add(ImageAspect.Stencil);
            }
            return aspect;
        } else {
            return EnumSet.of(ImageAspect.Stencil);
        }
    }

    public static int textureTypeToVk(TextureType t) {
        return switch (t) {
            case Tex1D -> VK14.VK_IMAGE_TYPE_1D;
            case Tex2D -> VK14.VK_IMAGE_TYPE_2D;
            case Tex3D -> VK14.VK_IMAGE_TYPE_3D;
        };
    }

    public static int formatToVk(Format f) {
        return switch (f) {
            case UNDEFINED -> VK14.VK_FORMAT_UNDEFINED;
            case R8 -> VK14.VK_FORMAT_R8_UNORM;
            case RG8 -> VK14.VK_FORMAT_R8G8_UNORM;
            case RGB8 -> VK14.VK_FORMAT_R8G8B8_UNORM;
            case RGBA8 -> VK14.VK_FORMAT_R8G8B8A8_UNORM;
            case R8_SRGB -> VK14.VK_FORMAT_R8_SRGB;
            case RG8_SRGB -> VK14.VK_FORMAT_R8G8_SRGB;
            case RGB8_SRGB -> VK14.VK_FORMAT_R8G8B8_SRGB;
            case RGBA8_SRGB -> VK14.VK_FORMAT_R8G8B8A8_SRGB;
            case BGRA8 -> VK14.VK_FORMAT_B8G8R8A8_UNORM;
            case BGRA8_SRGB -> VK14.VK_FORMAT_B8G8R8A8_SRGB;
            case R16F -> VK14.VK_FORMAT_R16_SFLOAT;
            case RG16F -> VK14.VK_FORMAT_R16G16_SFLOAT;
            case RGB16F -> VK14.VK_FORMAT_R16G16B16_SFLOAT;
            case RGBA16F -> VK14.VK_FORMAT_R16G16B16A16_SFLOAT;
            case R32F -> VK14.VK_FORMAT_R32_SFLOAT;
            case RG32F -> VK14.VK_FORMAT_R32G32_SFLOAT;
            case RGB32F -> VK14.VK_FORMAT_R32G32B32_SFLOAT;
            case RGBA32F -> VK14.VK_FORMAT_R32G32B32A32_SFLOAT;
            case R64F -> VK14.VK_FORMAT_R64_SFLOAT;
            case RG64F -> VK14.VK_FORMAT_R64G64_SFLOAT;
            case RGB64F -> VK14.VK_FORMAT_R64G64B64_SFLOAT;
            case RGBA64F -> VK14.VK_FORMAT_R64G64B64A64_SFLOAT;
            case R8UI -> VK14.VK_FORMAT_R8_UINT;
            case RG8UI -> VK14.VK_FORMAT_R8G8_UINT;
            case RGB8UI -> VK14.VK_FORMAT_R8G8B8_UINT;
            case RGBA8UI -> VK14.VK_FORMAT_R8G8B8A8_UINT;
            case R16UI -> VK14.VK_FORMAT_R16_UINT;
            case RG16UI -> VK14.VK_FORMAT_R16G16_UINT;
            case RGB16UI -> VK14.VK_FORMAT_R16G16B16_UINT;
            case RGBA16UI -> VK14.VK_FORMAT_R16G16B16A16_UINT;
            case R32UI -> VK14.VK_FORMAT_R32_UINT;
            case RG32UI -> VK14.VK_FORMAT_R32G32_UINT;
            case RGB32UI -> VK14.VK_FORMAT_R32G32B32_UINT;
            case RGBA32UI -> VK14.VK_FORMAT_R32G32B32A32_UINT;
            case R64UI -> VK14.VK_FORMAT_R64_UINT;
            case RG64UI -> VK14.VK_FORMAT_R64G64_UINT;
            case RGB64UI -> VK14.VK_FORMAT_R64G64B64_UINT;
            case RGBA64UI -> VK14.VK_FORMAT_R64G64B64A64_UINT;
            case R8I -> VK14.VK_FORMAT_R8_SINT;
            case RG8I -> VK14.VK_FORMAT_R8G8_SINT;
            case RGB8I -> VK14.VK_FORMAT_R8G8B8_SINT;
            case RGBA8I -> VK14.VK_FORMAT_R8G8B8A8_SINT;
            case R16I -> VK14.VK_FORMAT_R16_SINT;
            case RG16I -> VK14.VK_FORMAT_R16G16_SINT;
            case RGB16I -> VK14.VK_FORMAT_R16G16B16_SINT;
            case RGBA16I -> VK14.VK_FORMAT_R16G16B16A16_SINT;
            case R32I -> VK14.VK_FORMAT_R32_SINT;
            case RG32I -> VK14.VK_FORMAT_R32G32_SINT;
            case RGB32I -> VK14.VK_FORMAT_R32G32B32_SINT;
            case RGBA32I -> VK14.VK_FORMAT_R32G32B32A32_SINT;
            case R64I -> VK14.VK_FORMAT_R64_SINT;
            case RG64I -> VK14.VK_FORMAT_R64G64_SINT;
            case RGB64I -> VK14.VK_FORMAT_R64G64B64_SINT;
            case RGBA64I -> VK14.VK_FORMAT_R64G64B64A64_SINT;
            case DEPTH16 -> VK14.VK_FORMAT_D16_UNORM;
            case DEPTH32F -> VK14.VK_FORMAT_D32_SFLOAT;
            case DEPTH24_STENCIL8 -> VK14.VK_FORMAT_D24_UNORM_S8_UINT;
            case DEPTH32F_STENCIL8 -> VK14.VK_FORMAT_D32_SFLOAT_S8_UINT;
            case STENCIL8 -> VK14.VK_FORMAT_S8_UINT;
        };
    }
    public static Format vkToFormat(int vk) {
        return switch (vk) {
            case VK14.VK_FORMAT_UNDEFINED -> Format.UNDEFINED;
            case VK14.VK_FORMAT_R8_UNORM -> Format.R8;
            case VK14.VK_FORMAT_R8G8_UNORM -> Format.RG8;
            case VK14.VK_FORMAT_R8G8B8_UNORM -> Format.RGB8;
            case VK14.VK_FORMAT_R8G8B8A8_UNORM -> Format.RGBA8;
            case VK14.VK_FORMAT_R8_SRGB -> Format.R8_SRGB;
            case VK14.VK_FORMAT_R8G8_SRGB -> Format.RG8_SRGB;
            case VK14.VK_FORMAT_R8G8B8_SRGB -> Format.RGB8_SRGB;
            case VK14.VK_FORMAT_R8G8B8A8_SRGB -> Format.RGBA8_SRGB;
            case VK14.VK_FORMAT_B8G8R8A8_UNORM -> Format.BGRA8;
            case VK14.VK_FORMAT_B8G8R8A8_SRGB -> Format.BGRA8_SRGB;
            case VK14.VK_FORMAT_R16_SFLOAT -> Format.R16F;
            case VK14.VK_FORMAT_R16G16_SFLOAT -> Format.RG16F;
            case VK14.VK_FORMAT_R16G16B16_SFLOAT -> Format.RGB16F;
            case VK14.VK_FORMAT_R16G16B16A16_SFLOAT -> Format.RGBA16F;
            case VK14.VK_FORMAT_R32_SFLOAT -> Format.R32F;
            case VK14.VK_FORMAT_R32G32_SFLOAT -> Format.RG32F;
            case VK14.VK_FORMAT_R32G32B32_SFLOAT -> Format.RGB32F;
            case VK14.VK_FORMAT_R32G32B32A32_SFLOAT -> Format.RGBA32F;
            case VK14.VK_FORMAT_R64_SFLOAT -> Format.R64F;
            case VK14.VK_FORMAT_R64G64_SFLOAT -> Format.RG64F;
            case VK14.VK_FORMAT_R64G64B64_SFLOAT -> Format.RGB64F;
            case VK14.VK_FORMAT_R64G64B64A64_SFLOAT -> Format.RGBA64F;
            case VK14.VK_FORMAT_R8_UINT -> Format.R8UI;
            case VK14.VK_FORMAT_R8G8_UINT -> Format.RG8UI;
            case VK14.VK_FORMAT_R8G8B8_UINT -> Format.RGB8UI;
            case VK14.VK_FORMAT_R8G8B8A8_UINT -> Format.RGBA8UI;
            case VK14.VK_FORMAT_R16_UINT -> Format.R16UI;
            case VK14.VK_FORMAT_R16G16_UINT -> Format.RG16UI;
            case VK14.VK_FORMAT_R16G16B16_UINT -> Format.RGB16UI;
            case VK14.VK_FORMAT_R16G16B16A16_UINT -> Format.RGBA16UI;
            case VK14.VK_FORMAT_R32_UINT -> Format.R32UI;
            case VK14.VK_FORMAT_R32G32_UINT -> Format.RG32UI;
            case VK14.VK_FORMAT_R32G32B32_UINT -> Format.RGB32UI;
            case VK14.VK_FORMAT_R32G32B32A32_UINT -> Format.RGBA32UI;
            case VK14.VK_FORMAT_R64_UINT -> Format.R64UI;
            case VK14.VK_FORMAT_R64G64_UINT -> Format.RG64UI;
            case VK14.VK_FORMAT_R64G64B64_UINT -> Format.RGB64UI;
            case VK14.VK_FORMAT_R64G64B64A64_UINT -> Format.RGBA64UI;
            case VK14.VK_FORMAT_R8_SINT -> Format.R8I;
            case VK14.VK_FORMAT_R8G8_SINT -> Format.RG8I;
            case VK14.VK_FORMAT_R8G8B8_SINT -> Format.RGB8I;
            case VK14.VK_FORMAT_R8G8B8A8_SINT -> Format.RGBA8I;
            case VK14.VK_FORMAT_R16_SINT -> Format.R16I;
            case VK14.VK_FORMAT_R16G16_SINT -> Format.RG16I;
            case VK14.VK_FORMAT_R16G16B16_SINT -> Format.RGB16I;
            case VK14.VK_FORMAT_R16G16B16A16_SINT -> Format.RGBA16I;
            case VK14.VK_FORMAT_R32_SINT -> Format.R32I;
            case VK14.VK_FORMAT_R32G32_SINT -> Format.RG32I;
            case VK14.VK_FORMAT_R32G32B32_SINT -> Format.RGB32I;
            case VK14.VK_FORMAT_R32G32B32A32_SINT -> Format.RGBA32I;
            case VK14.VK_FORMAT_R64_SINT -> Format.R64I;
            case VK14.VK_FORMAT_R64G64_SINT -> Format.RG64I;
            case VK14.VK_FORMAT_R64G64B64_SINT -> Format.RGB64I;
            case VK14.VK_FORMAT_R64G64B64A64_SINT -> Format.RGBA64I;
            case VK14.VK_FORMAT_D16_UNORM -> Format.DEPTH16;
            case VK14.VK_FORMAT_D32_SFLOAT -> Format.DEPTH32F;
            case VK14.VK_FORMAT_D24_UNORM_S8_UINT -> Format.DEPTH24_STENCIL8;
            case VK14.VK_FORMAT_D32_SFLOAT_S8_UINT -> Format.DEPTH32F_STENCIL8;
            case VK14.VK_FORMAT_S8_UINT -> Format.STENCIL8;
            default -> throw new IllegalArgumentException("Unknown vulkan format: " + vk);
        };
    }

    public static int sampleCountToVk(SampleCount sc) {
        return switch (sc) {
            case X1 -> VK14.VK_SAMPLE_COUNT_1_BIT;
            case X2 -> VK14.VK_SAMPLE_COUNT_2_BIT;
            case X4 -> VK14.VK_SAMPLE_COUNT_4_BIT;
            case X8 -> VK14.VK_SAMPLE_COUNT_8_BIT;
            case X16 -> VK14.VK_SAMPLE_COUNT_16_BIT;
            case X32 -> VK14.VK_SAMPLE_COUNT_32_BIT;
            case X64 -> VK14.VK_SAMPLE_COUNT_64_BIT;
        };
    }

    public static int imageTilingToVk(ImageTiling t) {
        return switch (t) {
            case Optimal -> VK14.VK_IMAGE_TILING_OPTIMAL;
            case Linear -> VK14.VK_IMAGE_TILING_LINEAR;
        };
    }

    public static long getPipelineStageFlags(EnumSet<PipelineStage> stage) {
        long flags = 0;
        for (PipelineStage s : stage) {
            flags |= pipelineStageToVk(s);
        }
        return flags;
    }

    public static long pipelineStageToVk(PipelineStage s) {
        return switch (s) {
            case None -> VK14.VK_PIPELINE_STAGE_2_NONE;
            case VertexShader -> VK14.VK_PIPELINE_STAGE_2_VERTEX_SHADER_BIT;
            case FragmentShader -> VK14.VK_PIPELINE_STAGE_2_FRAGMENT_SHADER_BIT;
            case ComputeShader -> VK14.VK_PIPELINE_STAGE_2_COMPUTE_SHADER_BIT;
            case GeometryShader -> VK14.VK_PIPELINE_STAGE_2_GEOMETRY_SHADER_BIT;
            case TessellationControlShader -> VK14.VK_PIPELINE_STAGE_2_TESSELLATION_CONTROL_SHADER_BIT;
            case TessellationEvaluatioinShader -> VK14.VK_PIPELINE_STAGE_2_TESSELLATION_EVALUATION_SHADER_BIT;
            case ColorAttachmentOutput -> VK14.VK_PIPELINE_STAGE_2_COLOR_ATTACHMENT_OUTPUT_BIT;
            case EarlyFragmentTests -> VK14.VK_PIPELINE_STAGE_2_EARLY_FRAGMENT_TESTS_BIT;
            case LateFragmentTests -> VK14.VK_PIPELINE_STAGE_2_LATE_FRAGMENT_TESTS_BIT;
            case Transfer -> VK14.VK_PIPELINE_STAGE_2_ALL_TRANSFER_BIT;
            case DrawIndirect -> VK14.VK_PIPELINE_STAGE_2_DRAW_INDIRECT_BIT;
            case VertexInput -> VK14.VK_PIPELINE_STAGE_2_VERTEX_INPUT_BIT;
            case Host -> VK14.VK_PIPELINE_STAGE_2_HOST_BIT;
            case AllCommands -> VK14.VK_PIPELINE_STAGE_2_ALL_COMMANDS_BIT;
        };
    }

    public static long getAccessTypeFlags(EnumSet<AccessType> access) {
        long flags = 0;
        for (AccessType a : access) {
            flags |= accessTypeToVk(a);
        }
        return flags;
    }

    public static long accessTypeToVk(AccessType a) {
        return switch (a) {
            case None -> VK14.VK_ACCESS_2_NONE;
            case ShaderRead -> VK14.VK_ACCESS_2_SHADER_READ_BIT;
            case ShaderWrite -> VK14.VK_ACCESS_2_SHADER_WRITE_BIT;
            case ColorAttachmentRead -> VK14.VK_ACCESS_2_COLOR_ATTACHMENT_READ_BIT;
            case ColorAttachmentWrite -> VK14.VK_ACCESS_2_COLOR_ATTACHMENT_WRITE_BIT;
            case DepthStencilAttachmentRead -> VK14.VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_READ_BIT;
            case DepthStencilAttachmentWrite -> VK14.VK_ACCESS_2_DEPTH_STENCIL_ATTACHMENT_WRITE_BIT;
            case TransferRead -> VK14.VK_ACCESS_2_TRANSFER_READ_BIT;
            case TransferWrite -> VK14.VK_ACCESS_2_TRANSFER_WRITE_BIT;
            case IndirectCommandRead -> VK14.VK_ACCESS_2_INDIRECT_COMMAND_READ_BIT;
            case VertexAttributeRead -> VK14.VK_ACCESS_2_VERTEX_ATTRIBUTE_READ_BIT;
            case IndexRead -> VK14.VK_ACCESS_2_INDEX_READ_BIT;
            case HostRead -> VK14.VK_ACCESS_2_HOST_READ_BIT;
            case HostWrite -> VK14.VK_ACCESS_2_HOST_WRITE_BIT;
        };
    }

    public static int commandBufferLevelToVk(CommandBufferLevel l) {
        return switch (l) {
            case Primary -> VK14.VK_COMMAND_BUFFER_LEVEL_PRIMARY;
            case Secondary -> VK14.VK_COMMAND_BUFFER_LEVEL_SECONDARY;
        };
    }

    public static int imageLayoutToVk(ImageLayout l) {
        return switch (l) {
            case Undefined -> VK14.VK_IMAGE_LAYOUT_UNDEFINED;
            case General -> VK14.VK_IMAGE_LAYOUT_GENERAL;
            case ColorAttachment -> VK14.VK_IMAGE_LAYOUT_COLOR_ATTACHMENT_OPTIMAL;
            case DepthStencilAttachment -> VK14.VK_IMAGE_LAYOUT_DEPTH_STENCIL_ATTACHMENT_OPTIMAL;
            case DepthStencilReadOnly -> VK14.VK_IMAGE_LAYOUT_DEPTH_STENCIL_READ_ONLY_OPTIMAL;
            case ShaderReadonly -> VK14.VK_IMAGE_LAYOUT_SHADER_READ_ONLY_OPTIMAL;
            case TransferSrc -> VK14.VK_IMAGE_LAYOUT_TRANSFER_SRC_OPTIMAL;
            case TransferDst -> VK14.VK_IMAGE_LAYOUT_TRANSFER_DST_OPTIMAL;
            case Present -> KHRSwapchain.VK_IMAGE_LAYOUT_PRESENT_SRC_KHR;
        };
    }

    public static int getAspectMask(EnumSet<ImageAspect> aspect) {
        int flags = 0;
        for (ImageAspect a : aspect) {
            flags |= aspectToVk(a);
        }
        return flags;
    }

    public static int aspectToVk(ImageAspect a) {
        return switch (a) {
            case Color -> VK14.VK_IMAGE_ASPECT_COLOR_BIT;
            case Depth -> VK14.VK_IMAGE_ASPECT_DEPTH_BIT;
            case Stencil -> VK14.VK_IMAGE_ASPECT_STENCIL_BIT;
            case Metadata -> VK14.VK_IMAGE_ASPECT_METADATA_BIT;
        };
    }
}
