package com.vke.core.rendering.vulkan.device;

import com.vke.api.event2.EventBus;
import com.vke.api.logger.LogLevel;
import com.vke.api.logger.Logger;
import com.vke.api.rendering.abstraction.BasicRenderAllocator;
import com.vke.api.rendering.abstraction.renderer.RenderDevice;
import com.vke.api.rendering.abstraction.renderer.commands.CommandBuffer;
import com.vke.api.rendering.abstraction.renderer.commands.ImmediateSubmit;
import com.vke.api.rendering.abstraction.renderer.data.GpuBuffer;
import com.vke.api.rendering.abstraction.renderer.data.IRenderAllocator;
import com.vke.api.rendering.abstraction.renderer.data.Sampler;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.api.rendering.abstraction.renderer.enums.BackendType;
import com.vke.api.rendering.abstraction.renderer.enums.DeviceCapabilities;
import com.vke.api.rendering.abstraction.renderer.enums.QueueType;
import com.vke.api.rendering.abstraction.renderer.enums.ShaderType;
import com.vke.api.rendering.abstraction.renderer.swapchain.Swapchain;
import com.vke.api.rendering.vulkan.pipeline.ComputePipelineData;
import com.vke.api.rendering.vulkan.pipeline.RenderPipelineData;
import com.vke.core.EngineCreateInfo;
import com.vke.core.FileIdentifier;
import com.vke.core.VKEngine;
import com.vke.core.VkeProperties;
import com.vke.core.image.Bitmap;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.memory.AutoHeapAllocator;
import com.vke.core.rendering.reflection2.ShaderPreprocessor;
import com.vke.core.rendering.reflection2.service.ShaderReflector2;
import com.vke.core.rendering.vulkan.VKEvents;
import com.vke.core.rendering.vulkan.VulkanFrame;
import com.vke.core.rendering.vulkan.buffers.VulkanGpuBuffer;
import com.vke.core.rendering.vulkan.command.ImmediateCommandPoolManager;
import com.vke.core.rendering.vulkan.command.VulkanCmdBuffers;
import com.vke.core.rendering.vulkan.createInfos.LogicalDeviceCreateInfo;
import com.vke.core.rendering.vulkan.createInfos.VulkanCreateInfo;
import com.vke.core.rendering.vulkan.pipeline.VulkanComputePipeline;
import com.vke.core.rendering.vulkan.pipeline.VulkanRenderPipeline;
import com.vke.core.rendering.vulkan.sampler.VulkanSampler;
import com.vke.core.rendering.vulkan.service.VulkanRenderSystem;
import com.vke.core.rendering.vulkan.service.VulkanRenderer;
import com.vke.core.rendering.vulkan.shader.VulkanShader;
import com.vke.core.rendering.vulkan.shader.service.ShaderCompiler;
import com.vke.core.rendering.vulkan.swapchain.VulkanSwapchain;
import com.vke.core.rendering.vulkan.sync.VulkanFence;
import com.vke.core.rendering.vulkan.sync.VulkanSemaphore;
import com.vke.core.rendering.vulkan.texture.VulkanTexture;
import com.vke.core.rendering.vulkan.texture.VulkanTextureUploadQueue;
import com.vke.core.rendering.vulkan.utils.VKUtils;
import com.vke.core.services2.Services;
import com.vke.utils.exception.Unreachable;
import com.vke.utils.io.ByteBufferBackedInputStream;
import com.vke.utils.tuple.Pair;
import org.lwjgl.PointerBuffer;
import org.lwjgl.glfw.GLFWVulkan;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.util.vma.VmaAllocatorCreateInfo;
import org.lwjgl.util.vma.VmaVulkanFunctions;
import org.lwjgl.vulkan.*;

import java.io.IOException;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.LongBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicLong;

public class VulkanRenderDevice implements RenderDevice {

    private static final String HERE = "RenderDevice@VulkanImpl";

    private static final VkDebugUtilsMessengerCallbackEXTI debugMessengerCallback = (severity, type, pCallbackData, pUserData) -> {
        VkDebugUtilsMessengerCallbackDataEXT data = VkDebugUtilsMessengerCallbackDataEXT.create(pCallbackData);
        LoggerFactory.get("VK-Debug").log(LogLevel.fromVkMessageSeverity(severity), "%s: %s".formatted(VKUtils.getDebugMessageType(type), data.pMessageString()));
        return VK14.VK_FALSE;
    };

    private static final AtomicLong SHADER_ID = new AtomicLong();

    private VkInstance instance;
    private PhysicalDevice physicalDevice;
    private LogicalDevice logicalDevice;
    private long debugMessenger, surface;
    private long vmaAllocator;

    private final VulkanQueue graphicsQueue, presentQueue, computeQueue, transferQueue;

    private final DeviceCapabilities cachedCapabilities;

    private final VulkanTextureUploadQueue textureUploadQueue;
    private final ImmediateCommandPoolManager immediateSubmitManager;
    private final BasicRenderAllocator renderAllocator;

    // Engine infos
    private final EngineCreateInfo engineCreateInfo;
    private final VulkanCreateInfo vulkanCreateInfo;
    private final VKEngine engine;
    private final VulkanRenderSystem context;
    private final VulkanRenderer renderer;

    private final AutoHeapAllocator alloc;

    private VkAllocationCallbacks pCallbacks;

    public final Logger logger;

    private final EventBus eventBus;

    // Experimental new backend
    public static com.vke.core.rendering2.vulkan.device.VulkanRenderDevice e;

    public VulkanRenderDevice(VulkanRenderSystem context) {
        this.engine = context.getEngine();
        this.context = context;
        this.renderer = context.renderer();
        this.engineCreateInfo = renderer.getCreateInfo();
        this.vulkanCreateInfo = engineCreateInfo.vulkanCreateInfo;
        this.alloc = new AutoHeapAllocator();
        this.logger = LoggerFactory.get("Vulkan Setup");
        this.eventBus = context.service(Services.EVENT_BUS);

        if (VkeProperties.useExperimentalVulkan2(context)) {
            e = new com.vke.core.rendering2.vulkan.device.VulkanRenderDevice(new com.vke.core.rendering2.vulkan.VulkanRenderSystem(context));
            this.instance = e.instance;
            this.debugMessenger = e.debugMessenger;
            this.physicalDevice = new PhysicalDevice(e.physicalDevice.device);

            setupSurface();
            initLogicalDevice();
            setupVmaAllocator();
        } else {
            initInstance();
            setupDebugMessenger(this.instance, engine);
            setupSurface();
            setupPhysicalDevice();
            initLogicalDevice();
            setupVmaAllocator();
        }

        cachedCapabilities = physicalDevice.getDeviceCapabilities();
        this.graphicsQueue = logicalDevice.getQueue(QueueType.GRAPHICS);
        this.presentQueue = logicalDevice.getQueue(QueueType.PRESENT);
        this.computeQueue = logicalDevice.getQueue(QueueType.COMPUTE);
        this.transferQueue = logicalDevice.getQueue(QueueType.TRANSFER);
        this.textureUploadQueue = new VulkanTextureUploadQueue(context);
        this.immediateSubmitManager = new ImmediateCommandPoolManager(context);
        this.renderAllocator = new BasicRenderAllocator();
    }

    private void initInstance() {
        if (!engineCreateInfo.releaseMode) vulkanCreateInfo.extensions.add(EXTDebugUtils.VK_EXT_DEBUG_UTILS_EXTENSION_NAME);

        ArrayList<String> usedExtensions = new ArrayList<>();
        ArrayList<String> usedLayers = new ArrayList<>();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            PointerBuffer validationLayers = null;

            PointerBuffer extensions = DeviceUtils.collectRequiredExtensions(alloc, vulkanCreateInfo.extensions, usedExtensions);

            if (engine.isDebugMode()) {
                validationLayers = DeviceUtils.collectValidationLayers(alloc, usedLayers);
            }

            VkApplicationInfo appInfo = VkApplicationInfo.calloc(stack)
                    .sType(VK14.VK_STRUCTURE_TYPE_APPLICATION_INFO)
                    .pApplicationName(stack.UTF8(engineCreateInfo.applicationName))
                    .applicationVersion(engineCreateInfo.applicationVersion.getVkFormatVersion())
                    .pEngineName(stack.UTF8(engineCreateInfo.engine))
                    .engineVersion(engineCreateInfo.engineVersion.getVkFormatVersion())
                    .apiVersion(vulkanCreateInfo.apiVersion.getVkFormatVersion());

            VkInstanceCreateInfo createInfo = VkInstanceCreateInfo.calloc(stack)
                    .sType(VK14.VK_STRUCTURE_TYPE_INSTANCE_CREATE_INFO)
                    .pApplicationInfo(appInfo)
                    .ppEnabledExtensionNames(extensions);
//
//            // TODO: remove this later
//            IntBuffer pValidationFeatures = stack.mallocInt(1);
//            pValidationFeatures.put(0, 4);
//
//            VkValidationFeaturesEXT validationFeatures = VkValidationFeaturesEXT.calloc(stack)
//                    .sType$Default()
//                    .pEnabledValidationFeatures(pValidationFeatures);
//
//            createInfo.pNext(validationFeatures);

            if (validationLayers != null) {
                createInfo.ppEnabledLayerNames(validationLayers);
            }

            VKEvents.PreInstanceCreated preInstanceCreatedEvent = new VKEvents.PreInstanceCreated(createInfo);
            eventBus.fire(preInstanceCreatedEvent);
            pCallbacks = preInstanceCreatedEvent.callbacks;

            /**  Instance Creation  **/
            PointerBuffer pInstance = stack.mallocPointer(1);

            if (VK14.vkCreateInstance(createInfo, pCallbacks, pInstance) != VK14.VK_SUCCESS) {
                engine.throwException(new IllegalStateException("VkInstance couldn't be created"), HERE);
            }

            this.instance = new VkInstance(pInstance.get(0), createInfo);

            eventBus.fire(new VKEvents.InstanceCreated());
        }
    }

    private void setupDebugMessenger(VkInstance instance, VKEngine engine) {
        if (engineCreateInfo.releaseMode) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkDebugUtilsMessengerCreateInfoEXT debugMessengerCreateInfo = VkDebugUtilsMessengerCreateInfoEXT.calloc(stack)
                    .sType$Default()
                    .messageSeverity(EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_ERROR_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_WARNING_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_INFO_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_SEVERITY_VERBOSE_BIT_EXT)
                    .messageType(EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_TYPE_GENERAL_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_TYPE_VALIDATION_BIT_EXT |
                            EXTDebugUtils.VK_DEBUG_UTILS_MESSAGE_TYPE_PERFORMANCE_BIT_EXT)
                    .pfnUserCallback(debugMessengerCallback);

            LongBuffer pMessenger = stack.mallocLong(1);

            if (EXTDebugUtils.vkCreateDebugUtilsMessengerEXT(instance, debugMessengerCreateInfo, null, pMessenger) != VK14.VK_SUCCESS) {
                engine.throwException(new IllegalStateException("Debug Messenger couldn't be created!"), HERE);
            }
            debugMessenger = pMessenger.get(0);
        }
    }

    private void setupSurface() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            LongBuffer pSurface = stack.mallocLong(1);
            GLFWVulkan.glfwCreateWindowSurface(instance, engine.getWindow().id().value(), null, pSurface);
            surface = pSurface.get(0);
        }
    }

    private void setupPhysicalDevice() {
        physicalDevice = DeviceUtils.pickGpu(this.instance,
                this.surface,
                this.eventBus,
                this.logger,
                this.engineCreateInfo,
                this.vulkanCreateInfo.gpuExtensions);
        logger.info("Using GPU: " + physicalDevice.getName());
    }

    private void initLogicalDevice() {
        LogicalDeviceCreateInfo deviceCreateInfo = new LogicalDeviceCreateInfo();
        deviceCreateInfo.physicalDevice = physicalDevice.getDevice();
        deviceCreateInfo.physicalDeviceWrapper = physicalDevice;
        deviceCreateInfo.engineCreateInfo = engineCreateInfo;
        deviceCreateInfo.surfaceHandle = surface;
        logicalDevice = new LogicalDevice(engine, deviceCreateInfo);
    }

    private void setupVmaAllocator() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VmaVulkanFunctions vmaFuncs = VmaVulkanFunctions.calloc(stack)
                    .set(instance, logicalDevice.getDevice());

            VmaAllocatorCreateInfo vmaInfo = VmaAllocatorCreateInfo.calloc(stack)
                    .pVulkanFunctions(vmaFuncs)
                    .flags(Vma.VMA_ALLOCATOR_CREATE_BUFFER_DEVICE_ADDRESS_BIT)
                    .physicalDevice(physicalDevice.getDevice())
                    .device(logicalDevice.getDevice())
                    .instance(instance);

            PointerBuffer pVmaAlloc = stack.mallocPointer(1);
            Vma.vmaCreateAllocator(vmaInfo, pVmaAlloc);
            vmaAllocator = pVmaAlloc.get(0);
        }
    }

    @Override
    public BackendType backend() {
        return BackendType.VULKAN;
    }

    @Override
    public DeviceCapabilities capabilities() {
        return cachedCapabilities;
    }

    public VulkanGpuBuffer createBuffer(GpuBuffer.Description info) {
        return new VulkanGpuBuffer(context, info);
    }

    @Override
    public VulkanTexture createTexture(Texture.TextureDesc info) {
        return new VulkanTexture(this.context, info);
    }

    @Override
    public VulkanSampler createSampler(Sampler.Description info) {
        return new VulkanSampler(this.context, info);
    }

    @Override
    public VulkanShader createShader(FileIdentifier identifier, ShaderType shaderType) throws IOException {
        Pair<String, ShaderPreprocessor.ShaderMetadata> processed = ShaderPreprocessor.getInstance(getRenderer()).process(identifier);
        byte[] bytes = processed.v1.getBytes(StandardCharsets.UTF_8);

        ByteBuffer spirv;
        try {
            if (identifier.equals(FileIdentifier.of("./assets:vke:assets/global/shaders/deferred/light_pass.fsh"))) {
                System.out.println();
            }

            spirv = engine.<ShaderCompiler>service(Services.SHADER_COMPILER).compileGlslToSpirV(bytes, shaderType, identifier);
        } catch (Exception e) {
            engine.throwException(e, "Compile Shader");
            throw new Unreachable();
        }

        if (spirv.remaining() == 0) {
            throw new IOException("Could not compile shader " + identifier + ", no spir-v was generated.");
        }

        VulkanShader shader = new VulkanShader(context, spirv, shaderType, SHADER_ID.get());
        logger.trace("Creating Shader " + identifier + " for ID: " + SHADER_ID.get());

        try (InputStream spirvStream = new ByteBufferBackedInputStream(spirv)) {
            // Only caches the IR and caches the reflected shader so the performance cost is negligible.
            ShaderReflector2 reflector2 = engine.service(Services.SHADER_REFLECTION2);
            reflector2.reflect(SHADER_ID.getAndIncrement(), identifier.dropPrefix(), spirvStream, shaderType, processed.v2);
        }

        return shader;
    }

    @Override
    public void submit(CommandBuffer buffers, CommandBuffer.SubmitInfo info) {
        if (!(buffers instanceof VulkanCmdBuffers cmd)) throw new IllegalStateException("Provided non vulkan command buffers object to vulkan render device!");
        long pFence = info.getFence() == null ? VK14.VK_NULL_HANDLE : ((VulkanFence) info.getFence()).getHandle();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandBufferSubmitInfo.Buffer cmdSubmitInfo = VkCommandBufferSubmitInfo.calloc(1, stack);
            cmdSubmitInfo.get(0)
                    .sType$Default()
                    .deviceMask(0)
                    .commandBuffer(cmd.getBuffer());

            VkSemaphoreSubmitInfo.Buffer waitInfo = null;
            VkSemaphoreSubmitInfo.Buffer signalInfo = null;

            // TODO: Fix the stage masks
            if (info.getWaitSemaphore() != null) {
                waitInfo = VkSemaphoreSubmitInfo.calloc(1, stack);

                if (info.getType() == QueueType.GRAPHICS) {
                    waitInfo.put(0, VulkanSemaphore.getDefaultSubmitInfo(stack, (VulkanSemaphore) info.getWaitSemaphore(), VK14.VK_PIPELINE_STAGE_2_ALL_COMMANDS_BIT));
                } else {
                    waitInfo.put(0, VulkanSemaphore.getDefaultSubmitInfo(stack, (VulkanSemaphore) info.getWaitSemaphore(), VK14.VK_PIPELINE_STAGE_2_ALL_COMMANDS_BIT));
                }
            }

            if (info.getSignalSemaphore() != null) {
                signalInfo = VkSemaphoreSubmitInfo.calloc(1, stack);

                if (info.getType() == QueueType.GRAPHICS) {
                    signalInfo.put(0, VulkanSemaphore.getDefaultSubmitInfo(stack, (VulkanSemaphore) info.getSignalSemaphore(), VK14.VK_PIPELINE_STAGE_2_ALL_COMMANDS_BIT));
                } else {
                    signalInfo.put(0, VulkanSemaphore.getDefaultSubmitInfo(stack, (VulkanSemaphore) info.getSignalSemaphore(), VK14.VK_PIPELINE_STAGE_2_ALL_COMMANDS_BIT));
                }
            }

            VkSubmitInfo2.Buffer submitInfo = VkSubmitInfo2.calloc(1, stack);
            submitInfo.get(0)
                    .sType$Default()
                    .pCommandBufferInfos(cmdSubmitInfo)
                    .pWaitSemaphoreInfos(waitInfo)
                    .pSignalSemaphoreInfos(signalInfo);

            VkQueue queue = this.logicalDevice.getQueue(info.getType()).vk();
            int log = VK14.vkQueueSubmit2(queue, submitInfo, pFence);
            if (log != VK14.VK_SUCCESS) {
                logger.warn("Failed to submit queue! Reason: %d", log);
            }
        }
    }

    @Override
    public VulkanRenderPipeline createRenderPipeline(RenderPipelineData data) {
        return new VulkanRenderPipeline(context, data);
    }

    @Override
    public VulkanComputePipeline createComputePipeline(ComputePipelineData data) {
        return new VulkanComputePipeline(context, data);
    }

    @Override
    public ImmediateSubmit immediateSubmit(QueueType qt, boolean useSignalSemaphore, boolean useFence) {
        return immediateSubmitManager.immediate(qt, useSignalSemaphore, useFence);
    }

    @Override
    public void waitIdle() {
        VK14.vkDeviceWaitIdle(this.logicalDevice.getDevice());
    }

    @Override
    public VulkanSwapchain createSwapchain(Swapchain.Description info) {
        return new VulkanSwapchain(info, context);
    }

    public void _queueTextureUpload(VulkanTexture texture, Bitmap pixels) {
        textureUploadQueue.enqueue(texture, pixels);
    }

    public boolean _queueTextureEmpty() {
        return textureUploadQueue.isEmpty();
    }

    public void _queueTextureExecute() {
        textureUploadQueue.execute();
    }

    @Override
    public ByteBuffer allocate(int size) {
        return MemoryUtil.memAlloc(size);
    }

    @Override
    public void freeAllocation(ByteBuffer buffer) {
        MemoryUtil.memFree(buffer);
    }

    @Override
    public IRenderAllocator allocator() {
        return renderAllocator;
    }

    @Override
    public ByteBuffer allocateManaged(int size) {
        return alloc.alloc(size).getHeapObject();
    }

    public VulkanFrame[] createFrames() {
        VulkanFrame[] frames = new VulkanFrame[vulkanCreateInfo.framesInFlight];

        for (int i = 0; i < vulkanCreateInfo.framesInFlight; i++) {
            frames[i] = new VulkanFrame(context);
        }

        return frames;
    }

    @Override
    public void free() {
        renderAllocator.close();
        immediateSubmitManager.free();
        KHRSurface.vkDestroySurfaceKHR(instance, surface, null);
        Vma.vmaDestroyAllocator(vmaAllocator);
        if (debugMessenger != VK14.VK_NULL_HANDLE)
            EXTDebugUtils.vkDestroyDebugUtilsMessengerEXT(instance, debugMessenger, null);
        logicalDevice.free();
        VK14.vkDestroyInstance(instance, pCallbacks);
        eventBus.fire(new VKEvents.InstanceDestroyed());
        alloc.close();
    }

    /** GETTERS **/
    public PhysicalDevice getPhysicalDevice() {
        return physicalDevice;
    }

    public LogicalDevice getLogicalDevice() {
        return logicalDevice;
    }

    public VkDevice vkLogicalDevice() { return logicalDevice.getDevice(); }
    public VkPhysicalDevice physicalDevice() { return physicalDevice.getDevice(); }

    public long getSurface() {
        return surface;
    }

    public VulkanQueue getQueue(QueueType type) {
        return logicalDevice.getQueue(type);
    }

    public boolean isSeparateGraphicsPresent() {
        return logicalDevice.separateGraphicsPresentFamilies;
    }

    public long getVmaAllocator() {
        return vmaAllocator;
    }

    public VKEngine getEngine() { return this.engine; }

    public VulkanRenderer getRenderer() {
        return renderer;
    }

    public VulkanQueue getGraphicsQueue() {
        return graphicsQueue;
    }

    public VulkanQueue getPresentQueue() {
        return presentQueue;
    }

    public VulkanQueue getComputeQueue() {
        return computeQueue;
    }

    public VulkanQueue getTransferQueue() {
        return transferQueue;
    }
}
