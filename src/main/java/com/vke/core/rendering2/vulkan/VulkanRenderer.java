package com.vke.core.rendering2.vulkan;

import com.carrotsearch.hppc.IntArrayList;
import com.vke.api.framable.Framable;
import com.vke.api.logger.LogLevel;
import com.vke.api.logger.Logger;
import com.vke.api.rendering2.renderer.QueueType;
import com.vke.api.rendering2.service.Renderer;
import com.vke.api.rendering2.renderer.target.TextureRenderTarget;
import com.vke.api.rendering2.renderer.target.WindowRenderTarget;
import com.vke.api.rendering2.renderer.textures.ImageState;
import com.vke.api.services2.ServiceImpl;
import com.vke.core.VKEngine;
import com.vke.core.VkeProperties;
import com.vke.core.framable.service.FramableManager;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.rendering2.target.service.RenderTargetManager;
import com.vke.core.rendering2.vulkan.command.VulkanCmdBuffers;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import com.vke.core.rendering2.vulkan.swapchain.VulkanSwapchain;
import com.vke.core.rendering2.vulkan.sync.VulkanFence;
import com.vke.core.rendering2.vulkan.sync.VulkanFrame;
import com.vke.core.rendering2.vulkan.sync.VulkanSemaphore;
import com.vke.core.rendering2.vulkan.texture.VulkanTexture;
import com.vke.core.services2.Services;
import com.vke.core.window2.service.WindowManager;
import org.lwjgl.system.Configuration;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.KHRSwapchain;
import org.lwjgl.vulkan.VkPresentInfoKHR;

import java.util.ArrayList;
import java.util.List;

public class VulkanRenderer extends ServiceImpl implements Framable, Renderer {

    public static final String BACKEND = "vke:vulkan";
    public static final Logger LOGGER = LoggerFactory.get("Vulkan Renderer");

    private final ArrayList<VulkanCmdBuffers> buffers = new ArrayList<>();
    private final ArrayList<VulkanSemaphore> wait = new ArrayList<>();
    private final ArrayList<VulkanSemaphore> signal = new ArrayList<>();
    private final ArrayList<VulkanSwapchain> swapchains = new ArrayList<>();
    private final IntArrayList swapchainImages = new IntArrayList();

    private VulkanRenderSystem sys;
    private RenderTargetManager rtm;
    private FramableManager framableManager;
    private WindowManager wm;

    VulkanRenderDevice device;

    FrameCounter frameCounter;
    private VulkanFrame framesInFlight[];

    public VulkanRenderer(VKEngine engine) {
        super(Services.RENDERER, engine);
        Configuration.STACK_SIZE.set(256);
    }

    @Override
    protected void onInitialize() {
        LOGGER.info("Initializing Vulkan Renderer");

        if (VkeProperties.eventBusTraceLogger(engine)) {
            LOGGER.minimumLogLevel(LogLevel.TRACE);
        }

        this.sys = new VulkanRenderSystem(engine, this);
        this.frameCounter = new FrameCounter(sys);

        this.device = new VulkanRenderDevice(sys);

        this.rtm = engine.service(Services.RENDER_TARGET_MANAGER);
        this.framableManager = engine.service(Services.FRAMABLE_MANAGER);
        this.wm = engine.service(Services.WINDOW_MANAGER);

        this.framesInFlight = new VulkanFrame[frameCounter.getFramesInFlight()];

        for (int i = 0; i < framesInFlight.length; i++) {
            framesInFlight[i] = new VulkanFrame(sys);
        }

        this.framableManager.registerFramable(this);
    }

    @Override
    public void preFrame() {
        VulkanFrame frame = framesInFlight[frameCounter.getFrameIndex()];
        VulkanFence frameFence = frame.frameInFlightFence;
        frameFence.waitForFence();
        frameFence.reset();
        frame.pool.reset();
        frame.buffers.begin();

        Framable framables = framableManager.getAllFramables();
        framables.preRendering();
    }

    @Override
    public void onDraw() {
        VulkanFrame frame = framesInFlight[frameCounter.getFrameIndex()];
        buffers.clear();
        wait.clear();
        signal.clear();
        swapchains.clear();
        swapchainImages.clear();

        for (TextureRenderTarget target : rtm.getActiveTextureTargets()) {
            // TODO: render
        }

        for (WindowRenderTarget window : rtm.getActiveWindowTargets()) {
            if (!window.canRender()) continue;
            if (!window.acquireImage()) continue;

            VulkanTexture tex = (VulkanTexture) window.renderTarget();

            VulkanCmdBuffers cmd = frame.getBuffers(window.windowId());
            cmd.begin();
            // fuck you
            tex.transition(cmd, ImageState.Present);
            cmd.end();

            buffers.add(cmd);
            wait.add((VulkanSemaphore) window.getImageAvailable());
            signal.add((VulkanSemaphore) window.getRenderFinished());
            swapchains.add((VulkanSwapchain) window.getSwapchain());
            swapchainImages.add(window.getSwapchain().currentImageIndex());
        }

        device.submit(QueueType.Graphics, frame.frameInFlightFence, buffers.toArray(new VulkanCmdBuffers[0]),
                wait.toArray(new VulkanSemaphore[0]), signal.toArray(new VulkanSemaphore[0]));

        if (swapchains.isEmpty()) return;
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkPresentInfoKHR pi = VkPresentInfoKHR.calloc(stack)
                    .sType$Default()
                    .pImageIndices(stack.ints(swapchainImages.stream().toArray()))
                    .pSwapchains(stack.longs(swapchains.stream().mapToLong(VulkanSwapchain::getHandle).toArray()))
                    .pWaitSemaphores(stack.longs(signal.stream().mapToLong(VulkanSemaphore::getHandle).toArray()))
                    .swapchainCount(swapchains.size());

            KHRSwapchain.vkQueuePresentKHR(swapchains.getFirst().getSurface().presentQueue().getQueue(), pi);
        }
    }

    @Override
    public void postFrame() {
        VulkanFrame frame = framesInFlight[frameCounter.getFrameIndex()];
        // May need to transition some images earlier
        frame.buffers.end();

        Framable framables = framableManager.getAllFramables();
        framables.postRendering();

        this.frameCounter.nextFrame();
    }

    // region Getters
    @Override
    public VulkanRenderSystem renderSystem() {
        return this.sys;
    }
    public VulkanRenderDevice getDevice() {
        return device;
    }
    // endregion

    @Override
    public List<String> dependencies() {
        return List.of(Services.SHADER_COMPILER/*, Services.ASSET_MANAGER, Services.SCENE_MANAGER, Services.GRAPH_MANAGER*/);
    }

    @Override
    public void free() {
        this.device.waitIdle();
        this.device.free();
    }
}
