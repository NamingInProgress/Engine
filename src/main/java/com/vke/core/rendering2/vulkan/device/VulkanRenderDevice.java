package com.vke.core.rendering2.vulkan.device;

import com.vke.api.app.Version;
import com.vke.api.event2.EventBus;
import com.vke.api.rendering2.renderer.QueueType;
import com.vke.api.rendering2.renderer.RenderAllocator;
import com.vke.api.rendering2.renderer.RenderDevice;
import com.vke.api.rendering2.renderer.buffer.GpuBuffer;
import com.vke.api.rendering.abstraction.renderer.data.ImmediateSubmit;
import com.vke.api.rendering2.renderer.commands.CommandBuffer;
import com.vke.api.rendering2.renderer.shader.Shader;
import com.vke.api.rendering2.renderer.shader.ShaderType;
import com.vke.api.rendering2.renderer.sync.Fence;
import com.vke.api.rendering2.renderer.sync.Semaphore;
import com.vke.api.rendering2.renderer.textures.Sampler;
import com.vke.api.rendering2.renderer.textures.Texture;
import com.vke.core.EngineCreateInfo;
import com.vke.core.FileIdentifier;
import com.vke.core.VkeProperties;
import com.vke.core.memory.AutoHeapAllocator;
import com.vke.core.rendering.vulkan.sampler.VulkanSampler;
import com.vke.core.rendering2.vulkan.*;
import com.vke.core.rendering2.vulkan.buffer.VulkanGpuBuffer;
import com.vke.core.rendering2.vulkan.command.VulkanCmdBuffers;
import com.vke.core.rendering2.vulkan.sync.VulkanFence;
import com.vke.core.rendering2.vulkan.sync.VulkanSemaphore;
import com.vke.core.rendering2.vulkan.texture.VulkanTexture;
import com.vke.core.services2.Services;
import com.vke.utils.Utils;
import com.vke.utils.exception.Unreachable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.util.vma.VmaAllocatorCreateInfo;
import org.lwjgl.util.vma.VmaVulkanFunctions;
import org.lwjgl.vulkan.*;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.concurrent.atomic.AtomicReference;

public class VulkanRenderDevice implements RenderDevice {

    public static final int REQUIRED_QUEUE_FAMILY_BITS =
            VK14.VK_QUEUE_GRAPHICS_BIT |
            VK14.VK_QUEUE_COMPUTE_BIT |
            VK14.VK_QUEUE_TRANSFER_BIT;
    private static final String HERE = "Vulkan Render Device";

    private final VulkanRenderSystem sys;
    private final EventBus bus;
    private final AutoHeapAllocator alloc;
    private final RenderAllocator renderAlloc;

    private final AtomicReference<DeviceHealth> health = new AtomicReference<>(DeviceHealth.Healthy);
    private VkInstance instance;
    private VkAllocationCallbacks pCallbacks;
    private VulkanPhysicalDevice physicalDevice;
    private VulkanLogicalDevice logicalDevice;
    private long vmaAllocator;

    private VkDebugUtilsMessengerCallbackEXT debugUtilsMessengerCallback;
    private long debugMessenger;

    // TODO: REMOVE THIS ASAP BUT V22 APPARENTLY HAS A LIFE
    private final EngineCreateInfo eci;

    public VulkanRenderDevice(VulkanRenderSystem sys) {
        this.sys = sys;
        this.bus = sys.service(Services.EVENT_BUS);
        this.alloc = new AutoHeapAllocator();
        this.renderAlloc = new RenderAllocator();
        this.eci = sys.getEngine().getCreateInfo();

        HashSet<String> deviceExtensions = new HashSet<>();

        initializeInstance();
        if (VkeProperties.vulkanValidationLayers(sys)) {
            setupDebugMessenger();
        }
        choosePhysicalDevice(deviceExtensions);
        createLogicalDevice(deviceExtensions);
        setupVmaAllocator();
    }

    // region Vulkan Init
    private void initializeInstance() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            HashSet<String> instanceExtensions = new HashSet<>();
            HashSet<String> validationLayers = new HashSet<>();

            PointerBuffer layers = null;
            if (VkeProperties.vulkanValidationLayers(sys)) {
                validationLayers.add("VK_LAYER_KHRONOS_validation");
                instanceExtensions.add(EXTDebugUtils.VK_EXT_DEBUG_UTILS_EXTENSION_NAME);
                instanceExtensions.add(EXTValidationFeatures.VK_EXT_VALIDATION_FEATURES_EXTENSION_NAME);

                bus.fire(new VulkanEvents.ValidationLayersCollectionEvent(validationLayers));
                layers = VulkanUtils.getAndValidateLayers(sys, stack, validationLayers);
            }

            bus.fire(new VulkanEvents.InstanceExtensionCollectionEvent(instanceExtensions));
            PointerBuffer extensions = VulkanUtils.getAndValidateExtensions(sys, stack, instanceExtensions, validationLayers);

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

            if (VkeProperties.vulkanValidationLayers(sys)) {
                ArrayList<Integer> f = new ArrayList<>();
                if (VkeProperties.vulkanValidationSynchronization(sys)) {
                    f.add(EXTValidationFeatures.VK_VALIDATION_FEATURE_ENABLE_SYNCHRONIZATION_VALIDATION_EXT);
                }

                if (VkeProperties.vulkanValidationBestPractices(sys)) {
                    f.add(EXTValidationFeatures.VK_VALIDATION_FEATURE_ENABLE_BEST_PRACTICES_EXT);
                }

                if (VkeProperties.vulkanValidationDebugPrintf(sys)) {
                    f.add(EXTValidationFeatures.VK_VALIDATION_FEATURE_ENABLE_DEBUG_PRINTF_EXT);
                }

                if (VkeProperties.vulkanValidationGpuAssisted(sys)) {
                    f.add(EXTValidationFeatures.VK_VALIDATION_FEATURE_ENABLE_GPU_ASSISTED_EXT);
                    f.add(EXTValidationFeatures.VK_VALIDATION_FEATURE_ENABLE_GPU_ASSISTED_RESERVE_BINDING_SLOT_EXT);
                }

                if (!f.isEmpty()) {
                    IntBuffer features = stack.mallocInt(f.size());
                    for (Integer i : f) {
                        features.put(i);
                    }
                    features.flip();

                    VkValidationFeaturesEXT validationFeaturesEXT = VkValidationFeaturesEXT.calloc(stack)
                            .sType$Default()
                            .pEnabledValidationFeatures(features);
                    instanceCreateInfo.pNext(validationFeaturesEXT.address());
                }
            }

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
        this.debugUtilsMessengerCallback = VkDebugUtilsMessengerCallbackEXT.create((severity, type, pCallbackData, pUserData) -> {
            VkDebugUtilsMessengerCallbackDataEXT data = VkDebugUtilsMessengerCallbackDataEXT.create(pCallbackData);
            VulkanRenderer.LOGGER.log(VulkanUtils.fromVkMessageSeverity(severity), "%s: %s".formatted(VulkanUtils.getDebugMessageType(type), data.pMessageString()));
            return VK14.VK_FALSE;
        });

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
    private void choosePhysicalDevice(HashSet<String> deviceExtensions) {
        deviceExtensions.add(KHRSwapchain.VK_KHR_SWAPCHAIN_EXTENSION_NAME);
        bus.fire(new VulkanEvents.DeviceExtensionCollectionEvent(deviceExtensions));

        ArrayList<VulkanPhysicalDevice> allDevices = new ArrayList<>();

        int requiredQueueFamilyBits = VulkanRenderDevice.REQUIRED_QUEUE_FAMILY_BITS;
        Utils.getPropertyOrDefault(sys, VkeProperties.VULKAN_REQUIRED_DEVICE_FEATURES, VulkanDeviceFeatures.getInstance(sys));
        Utils.getPropertyOrDefault(sys, VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS, requiredQueueFamilyBits, (i) -> {
            int missing = requiredQueueFamilyBits & (~i);

            if (missing != 0) {
                VulkanRenderer.LOGGER.warn("VKE property %s is missing VKE required queue family bits. The bits will be merged", VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS);
                i |= requiredQueueFamilyBits;
                return i;
            }

            if (i != requiredQueueFamilyBits) {
                VulkanRenderer.LOGGER.info("Using additional required queue family bits. This may exclude certain GPUs from being chosen");
            }
            return null;
        });
        sys.blockProperty(VkeProperties.VULKAN_REQUIRED_DEVICE_FEATURES);
        sys.blockProperty(VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer count = stack.mallocInt(1);
            VK14.vkEnumeratePhysicalDevices(instance, count, null);

            PointerBuffer pDevices = stack.mallocPointer(count.get(0));
            VK14.vkEnumeratePhysicalDevices(instance, count, pDevices);

            int deviceCount = count.get(0);

            VulkanPhysicalDevice bestDeivce = null;
            long bestScore = 0;
            for (int i = 0; i < deviceCount; i++) {
                VkPhysicalDevice device = new VkPhysicalDevice(pDevices.get(i), instance);
                VulkanPhysicalDevice d = new VulkanPhysicalDevice(device);
                allDevices.add(d);

                String failReason = VulkanUtils.meetsRequirements(sys, d, deviceExtensions);
                if (failReason != null) {
                    VulkanRenderer.LOGGER.info("Rejecing device %s: %s", d.getName(), failReason);
                    bus.fire(new VulkanEvents.DeviceRejectedEvent(d, failReason));
                    continue;
                }

                long score = VulkanUtils.scoreDevice(d);
                VulkanEvents.DeviceEvaluatedEvent evaluateEvent = new VulkanEvents.DeviceEvaluatedEvent(sys, d, score, score > bestScore);
                boolean cancelled = bus.fire(evaluateEvent);
                if (!cancelled && score > bestScore) {
                    bestScore = score;
                    bestDeivce = d;
                }

                if (cancelled) {
                    VulkanRenderer.LOGGER.info("Device %s was rejected by %s: %s", d.getName(), evaluateEvent.getWhere(), evaluateEvent.getReason());
                }
            }

            if (bestDeivce == null) {
                sys.throwException(new IllegalStateException("Failed to find suitable GPU. The renderer can not be initiated."), HERE);
                throw new Unreachable();
            }

            bus.fire(new VulkanEvents.DeviceChosenEvent(bestDeivce, bestScore));
            VulkanRenderer.LOGGER.info("Using GPU: %s", bestDeivce.getName());

            allDevices.remove(bestDeivce);
            for (VulkanPhysicalDevice d : allDevices) {
                d.free();
            }

            this.physicalDevice = bestDeivce;
        }
    }

    private void createLogicalDevice(HashSet<String> deviceExtensions) {
        this.logicalDevice = new VulkanLogicalDevice(sys, this, deviceExtensions);
    }

    private void setupVmaAllocator() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VmaVulkanFunctions vmaFuncs = VmaVulkanFunctions.calloc(stack)
                    .set(instance, logicalDevice.getDevice());

            VmaAllocatorCreateInfo vmaCI = VmaAllocatorCreateInfo.calloc(stack)
                    .pVulkanFunctions(vmaFuncs)
                    .flags(Vma.VMA_ALLOCATOR_CREATE_BUFFER_DEVICE_ADDRESS_BIT)
                    .physicalDevice(physicalDevice.getDevice())
                    .device(logicalDevice.getDevice())
                    .instance(instance);

            PointerBuffer pVmaAlloc = stack.mallocPointer(1);
            Vma.vmaCreateAllocator(vmaCI, pVmaAlloc);
            vmaAllocator = pVmaAlloc.get(0);
        }
    }
    // endregion

    public int checkVk(int err, Throwable t, String where) {
        if (err == -4) {
            health.set(DeviceHealth.Lost);
            VulkanRenderer.LOGGER.fatal("Operation returned VkResult -4 (VK_ERROR_DEVICE_LOST)");
        }
        if (err < 0) {
            sys.throwException(t, where);
        }
        return err;
    }

    public VkInstance getInstance() { return instance; }
    public VulkanPhysicalDevice getPhysicalDevice() {
        return this.physicalDevice;
    }
    public VulkanLogicalDevice getLogicalDevice() {
        return logicalDevice;
    }
    public VkPhysicalDevice getPhysicalVkDevice() { return physicalDevice.getDevice(); }
    public VkDevice getVkDevice() { return logicalDevice.getDevice(); }
    public long getVmaAllocator() { return this.vmaAllocator; }

    public VulkanQueue getQueue(QueueType qt) {
        return logicalDevice.getQueue(qt);
    }

    @Override
    public String backendType() {
        return VulkanRenderer.BACKEND;
    }

    @Override
    public VulkanGpuBuffer createBuffer(GpuBuffer.Description desc) {
        return new VulkanGpuBuffer(sys, desc);
    }

    @Override
    public VulkanTexture createTexture(Texture.TextureDesc desc) {
        return null;
    }

    @Override
    public VulkanSampler createSampler(Sampler.SamplerDesc desc) {
        return new VulkanSampler(sys, desc);
    }

    @Override
    public Shader createShader(ShaderType type, FileIdentifier id) {
        return null;
    }

    @Override
    public ByteBuffer allocateManaged(int size) {
        return alloc.alloc(size).getHeapObject();
    }

    @Override
    public ByteBuffer allocate(int size) {
        return MemoryUtil.memAlloc(size);
    }

    @Override
    public void freeAllocation(ByteBuffer buf) {
        MemoryUtil.memFree(buf);
    }

    @Override
    public RenderAllocator allocator() {
        return renderAlloc;
    }

    @Override
    public void submit(QueueType type, Fence fence, CommandBuffer[] cmds, Semaphore[] waitSemaphores, Semaphore[] signalSemaphores) {
        if (cmds.length != waitSemaphores.length || cmds.length != signalSemaphores.length)
            sys.throwException(new IllegalStateException("Lengths do not math"), HERE);
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandBufferSubmitInfo.Buffer cmdBuf = VkCommandBufferSubmitInfo.calloc(cmds.length, stack);
            VkSemaphoreSubmitInfo.Buffer waitBuf = VkSemaphoreSubmitInfo.calloc(waitSemaphores.length, stack);
            VkSemaphoreSubmitInfo.Buffer signalBuf = VkSemaphoreSubmitInfo.calloc(signalSemaphores.length, stack);

            for (int i = 0; i < cmds.length; i++) {
                cmdBuf.get(i)
                        .sType$Default()
                        .commandBuffer(((VulkanCmdBuffers) cmds[i]).getHandle());
                waitBuf.get(i)
                        .sType$Default()
                        .semaphore(((VulkanSemaphore) waitSemaphores[i]).getHandle())
                        .stageMask(VK14.VK_PIPELINE_STAGE_2_ALL_COMMANDS_BIT);
                signalBuf.get(i)
                        .sType$Default()
                        .semaphore(((VulkanSemaphore) signalSemaphores[i]).getHandle())
                        .stageMask(VK14.VK_PIPELINE_STAGE_2_ALL_COMMANDS_BIT);
            }

            VkSubmitInfo2.Buffer submitInfo = VkSubmitInfo2.calloc(1, stack);
            submitInfo.get(0)
                    .sType$Default()
                    .pCommandBufferInfos(cmdBuf)
                    .pWaitSemaphoreInfos(waitBuf)
                    .pSignalSemaphoreInfos(signalBuf);

            VkQueue queue = getQueue(type).getQueue();
            checkVk(
                    VK14.vkQueueSubmit2(queue, submitInfo, fence == null ? VK14.VK_NULL_HANDLE : ((VulkanFence) fence).getHandle()),
                    new IllegalStateException("Failed to submit queue"),
                    HERE
            );
        }
    }


    @Override
    public ImmediateSubmit immediateSubmit(QueueType qt, boolean useSignalSemaphore, boolean useFence) {
        return null;
    }

    @Override
    public void waitIdle() {
        VK14.vkDeviceWaitIdle(getVkDevice());
    }

    @Override
    public void queueWaitIdle(QueueType type) {
        VK14.vkQueueWaitIdle(getLogicalDevice().getQueue(type).getQueue());
    }

    @Override
    public void free() {
        alloc.close();
        logicalDevice.free();
        if (debugUtilsMessengerCallback != null) {
            debugUtilsMessengerCallback.free();
            EXTDebugUtils.vkDestroyDebugUtilsMessengerEXT(instance, debugMessenger, null);
        }
        VK14.vkDestroyInstance(instance, pCallbacks);
    }

}
