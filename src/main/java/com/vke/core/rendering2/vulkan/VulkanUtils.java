package com.vke.core.rendering2.vulkan;

import com.vke.api.logger.LogLevel;
import com.vke.core.Context;
import com.vke.utils.StringUtils;
import com.vke.utils.console.ColorStringBuilder;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.EXTDebugUtils;
import org.lwjgl.vulkan.VK14;
import org.lwjgl.vulkan.VkExtensionProperties;
import org.lwjgl.vulkan.VkLayerProperties;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.HashSet;
import java.util.Set;

public class VulkanUtils {
    // region Create Utils
    public static PointerBuffer getAndValidateExtensions(Context ctx, MemoryStack stack, Set<String> extensions) {
        try (MemoryStack scratch = MemoryStack.stackPush()) {
            IntBuffer count = scratch.mallocInt(1);
            VK14.vkEnumerateInstanceExtensionProperties((ByteBuffer) null, count, null);

            VkExtensionProperties.Buffer props = VkExtensionProperties.malloc(count.get(0), scratch);
            VK14.vkEnumerateInstanceExtensionProperties((ByteBuffer) null, count, props);

            HashSet<String> missing = new HashSet<>();
            outer:
            for (String ext : extensions) {
                for (VkExtensionProperties p : props) {
                    String extName = p.extensionNameString();
                    if (extName.equals(ext)) continue outer;
                }
                missing.add(ext);
            }

            if (!missing.isEmpty()) {
                ctx.throwException(new IllegalStateException("Failed to find required instance extension(s): " +
                        StringUtils.joinNiceLanguage(missing.toArray(), true)), "VulkanUtils");
            }

            PointerBuffer extensionBuf = stack.callocPointer(extensions.size());
            for (String ext : extensions) {
                extensionBuf.put(stack.UTF8(ext));
            }
            extensionBuf.flip();

            return extensionBuf;
        }
    }

    public static PointerBuffer getAndValidateLayers(Context ctx, MemoryStack stack, Set<String> layers) {
        try (MemoryStack scratch = MemoryStack.stackPush()) {
            IntBuffer count = scratch.mallocInt(1);
            VK14.vkEnumerateInstanceLayerProperties(count, null);

            VkLayerProperties.Buffer props = VkLayerProperties.malloc(count.get(0), scratch);
            VK14.vkEnumerateInstanceLayerProperties(count, props);

            HashSet<String> missing = new HashSet<>();
            outer:
            for (String layer : layers) {
                for (VkLayerProperties p : props) {
                    String layerName = p.layerNameString();
                    if (layerName.equals(layer)) continue outer;
                }
                missing.add(layer);
            }

            if (!missing.isEmpty()) {
                ctx.throwException(new IllegalStateException("Failed to find required validation layer(s): " +
                        StringUtils.joinNiceLanguage(missing.toArray(), true)), "VulkanUtils");
            }

            PointerBuffer layersBuf = stack.callocPointer(layers.size());
            for (String layer : layers) {
                layersBuf.put(stack.UTF8(layer));
            }
            layersBuf.flip();

            return layersBuf;
        }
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
            default -> throw new IllegalStateException("Unexpected value: " + type);
        };
    }
}
