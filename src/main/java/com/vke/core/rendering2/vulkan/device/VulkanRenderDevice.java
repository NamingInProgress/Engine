package com.vke.core.rendering2.vulkan.device;

import com.vke.api.app.Version;
import com.vke.api.event2.EventBus;
import com.vke.core.EngineCreateInfo;
import com.vke.core.VkeProperties;
import com.vke.core.memory.AutoHeapAllocator;
import com.vke.core.rendering2.vulkan.VulkanEvents;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.VulkanRenderer;
import com.vke.core.rendering2.vulkan.VulkanUtils;
import com.vke.core.services2.Services;
import com.vke.utils.io.Disposable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;

import java.nio.LongBuffer;
import java.util.HashSet;

public class VulkanRenderDevice implements Disposable {

    private static final String HERE = "Vulkan Render Device";

    private final VulkanRenderSystem sys;
    private final EventBus bus;
    private final AutoHeapAllocator alloc;

    private VkInstance instance;
    private VkAllocationCallbacks pCallbacks;

    private VkDebugUtilsMessengerCallbackEXT debugUtilsMessengerCallback;
    private long debugMessenger;

    // TODO: REMOVE THIS ASAP BUT V22 APPARENTLY HAS A LIFE
    private final EngineCreateInfo eci;

    public VulkanRenderDevice(VulkanRenderSystem sys) {
        this.sys = sys;
        this.bus = sys.service(Services.EVENT_BUS);
        this.alloc = new AutoHeapAllocator();
        this.eci = sys.getEngine().getCreateInfo();

        initializeInstance();
        if (VkeProperties.vulkanValidationLayers(sys)) {
            setupDebugMessenger();
        }
    }

    private void initializeInstance() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            HashSet<String> instanceExtensions = new HashSet<>();
            bus.fire(new VulkanEvents.InstanceExtensionCollectionEvent(instanceExtensions));

            PointerBuffer extensions = VulkanUtils.getAndValidateExtensions(sys, stack, instanceExtensions);

            PointerBuffer layers = null;
            if (VkeProperties.vulkanValidationLayers(sys)) {
                HashSet<String> validationLayers = new HashSet<>();
                bus.fire(new VulkanEvents.ValidationLayersCollectionEvent(validationLayers));

                layers = VulkanUtils.getAndValidateLayers(sys, stack, validationLayers);
            }

            VkApplicationInfo appInfo = VkApplicationInfo.calloc(stack)
                    .sType$Default()
                    .pApplicationName(stack.UTF8(eci.applicationName))
                    .applicationVersion(eci.applicationVersion.getVkFormatVersion())
                    .pEngineName(stack.UTF8(eci.engine))
                    .engineVersion(eci.engineVersion.getVkFormatVersion())
                    .apiVersion(new Version(1, 4, 0).getVkFormatVersion());

            VkInstanceCreateInfo instanceCreateInfo = VkInstanceCreateInfo.calloc(stack)
                    .sType$Default()
                    .pApplicationInfo(appInfo)
                    .ppEnabledExtensionNames(extensions)
                    .ppEnabledLayerNames(layers);

            VulkanEvents.PreInstanceCreated preInstanceCreatedEvent = new VulkanEvents.PreInstanceCreated(sys);
            this.pCallbacks = preInstanceCreatedEvent.getCallbacks();

            PointerBuffer pInstance = stack.mallocPointer(1);

            int err = VK14.vkCreateInstance(instanceCreateInfo, pCallbacks, pInstance);
            if (err != VK14.VK_SUCCESS) {
                sys.throwException(new IllegalStateException("Failed to create VkInstance. Error code: " + err), HERE);
            }

            this.instance = new VkInstance(pInstance.get(0), instanceCreateInfo);
        }
    }
    private void setupDebugMessenger() {
        this.debugUtilsMessengerCallback = VkDebugUtilsMessengerCallbackEXT.create(
                (severity, type, pCallbackData, pUserData) -> {
                    VkDebugUtilsMessengerCallbackDataEXT data = VkDebugUtilsMessengerCallbackDataEXT.create(pCallbackData);
                    VulkanRenderer.LOGGER.log(VulkanUtils.fromVkMessageSeverity(severity), "%s: %s".formatted(VulkanUtils.getDebugMessageType(type), data.pMessageString()));
                    return VK14.VK_FALSE;
                }
        );

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkDebugUtilsMessengerCreateInfoEXT createInfo = VkDebugUtilsMessengerCreateInfoEXT.calloc(stack)
                    .sType$Default()
                    .messageSeverity(EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_ERROR_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_WARNING_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_INFO_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_VERBOSE_BIT_EXT)
                    .messageType(EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_TYPE_GENERAL_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_TYPE_VALIDATION_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_TYPE_PERFORMANCE_BIT_EXT)
                    .pfnUserCallback(debugUtilsMessengerCallback);

            LongBuffer pMessenger = stack.mallocLong(1);

            int err = EXTDebugUtils.vkCreateDebugUtilsMessengerEXT(instance, createInfo, null, pMessenger);
            if (err != VK14.VK_SUCCESS) {
                sys.throwException(new IllegalStateException("Failed to create VkDebugMessenger. Error code: " + err), HERE);
            }
            debugMessenger = pMessenger.get(0);
        }
    }

    @Override
    public void free() {
        if (debugUtilsMessengerCallback != null) {
            debugUtilsMessengerCallback.free();
            EXTDebugUtils.vkDestroyDebugUtilsMessengerEXT(instance, debugMessenger, null);
        }
        VK14.vkDestroyInstance(instance, pCallbacks);
    }
}
