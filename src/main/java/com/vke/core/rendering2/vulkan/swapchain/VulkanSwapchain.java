package com.vke.core.rendering2.vulkan.swapchain;

import com.vke.api.event2.EventBus;
import com.vke.api.rendering2.renderer.Format;
import com.vke.api.rendering2.renderer.QueueType;
import com.vke.api.rendering2.renderer.swapchain.Swapchain;
import com.vke.api.rendering2.renderer.swapchain.VSyncMode;
import com.vke.api.rendering2.renderer.sync.Semaphore;
import com.vke.api.rendering2.renderer.sync.SemaphoreType;
import com.vke.api.rendering2.renderer.textures.ImageAspect;
import com.vke.api.rendering2.renderer.textures.ImageUsage;
import com.vke.api.rendering2.renderer.textures.Texture;
import com.vke.api.rendering2.renderer.textures.TextureType;
import com.vke.core.VkeProperties;
import com.vke.core.rendering2.vulkan.VulkanEvents;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.VulkanUtils;
import com.vke.core.rendering2.vulkan.device.VulkanQueue;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import com.vke.core.rendering2.vulkan.sync.VulkanSemaphore;
import com.vke.core.rendering2.vulkan.texture.VulkanTexture;
import com.vke.core.rendering2.vulkan.window.VulkanSurface;
import com.vke.core.services2.Services;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;

import java.nio.IntBuffer;
import java.nio.LongBuffer;
import java.util.EnumSet;

public class VulkanSwapchain implements Swapchain {

    private static final String HERE = "VulkanSwapchain";

    private final VulkanRenderSystem sys;
    private final VulkanRenderDevice device;
    private final VulkanSurface surface;
    private final EventBus bus;

    private long handle;

    private VSyncMode vsync;
    private int currentImageIndex;

    private VulkanTexture[] images;
    private int width, height;

    private int imageCount;

    private VulkanSemaphore[] renderFinished;

    public VulkanSwapchain(VulkanRenderSystem sys, VulkanSurface surface, VSyncMode vsync) {
        this.sys = sys;
        this.device = sys.device();
        this.surface = surface;
        this.bus = sys.service(Services.EVENT_BUS);
        this.vsync = vsync;

        createSwapchain(VK14.VK_NULL_HANDLE);
        bus.fire(new VulkanEvents.SwapchainCreateEvent(this, surface, vsync));
    }

    private void createSwapchain(long oldHandle) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkPhysicalDevice dev = device.getPhysicalVkDevice();
            long s = surface.surface();

            VkSurfaceCapabilitiesKHR pCaps = VkSurfaceCapabilitiesKHR.calloc(stack);
            KHRSurface.vkGetPhysicalDeviceSurfaceCapabilitiesKHR(dev, s, pCaps);

            IntBuffer pFormatCount = stack.mallocInt(1);
            KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR(dev, s, pFormatCount, null);

            VkSurfaceFormatKHR.Buffer pFormats = VkSurfaceFormatKHR.calloc(pFormatCount.get(0), stack);
            KHRSurface.vkGetPhysicalDeviceSurfaceFormatsKHR(dev, s, pFormatCount, pFormats);

            IntBuffer pPresentModeCount = stack.mallocInt(1);
            KHRSurface.vkGetPhysicalDeviceSurfacePresentModesKHR(dev, s, pPresentModeCount, null);

            IntBuffer pPresentModes = stack.mallocInt(pPresentModeCount.get(0));
            System.out.println("PRESENT MODES: " + pPresentModeCount.get(0));
            KHRSurface.vkGetPhysicalDeviceSurfacePresentModesKHR(dev, s, pPresentModes, pPresentModes);


            VSyncMode presentMode = VulkanUtils.choosePresentMode(pPresentModes, vsync);
            VulkanEvents.SwapchainChoosePresentMode choosePresentModeEvent = new VulkanEvents.SwapchainChoosePresentMode(sys, pPresentModes, presentMode);
            bus.fire(choosePresentModeEvent);
            presentMode = choosePresentModeEvent.getOverriden() == null ? presentMode : choosePresentModeEvent.getOverriden();
            this.vsync = presentMode;

            System.out.println("Present mode: " + presentMode);

            VkSurfaceFormatKHR format = VulkanUtils.chooseFormat(pFormats);
            VkExtent2D extent = VkExtent2D.calloc(stack);
            VulkanUtils.chooseSwapchainExtent(extent, pCaps, surface);

            imageCount = VulkanUtils.chooseImageCount(pCaps);

            EnumSet<ImageUsage> imageUsage = EnumSet.of(ImageUsage.ColorAttachment, ImageUsage.TransferDst, ImageUsage.Sampled);

            VkSwapchainCreateInfoKHR ci = VkSwapchainCreateInfoKHR.calloc(stack)
                    .sType$Default()
                    .surface(s)
                    .minImageCount(imageCount)
                    .imageFormat(format.format())
                    .imageColorSpace(format.colorSpace())
                    .imageArrayLayers(1)
                    .imageUsage(VulkanUtils.getImageUsageFlags(imageUsage))
                    .preTransform(pCaps.currentTransform())
                    .compositeAlpha(KHRSurface.VK_COMPOSITE_ALPHA_OPAQUE_BIT_KHR)
                    .presentMode(VulkanUtils.vsyncModeToVk(presentMode))
                    .oldSwapchain(oldHandle)
                    .imageExtent(extent)
                    .clipped(true);

            VulkanQueue graphicsQueue = device.getQueue(QueueType.Graphics);
            VulkanQueue presentQueue = surface.presentQueue();

            if (!graphicsQueue.equals(presentQueue)) {
                IntBuffer indices = stack.ints(graphicsQueue.getFamilyIndex(), presentQueue.getFamilyIndex());

                ci.queueFamilyIndexCount(2);
                ci.pQueueFamilyIndices(indices);
                ci.imageSharingMode(VK14.VK_SHARING_MODE_CONCURRENT);
            } else {
                IntBuffer index = stack.ints(graphicsQueue.getFamilyIndex());

                ci.queueFamilyIndexCount(1);
                ci.pQueueFamilyIndices(index);
                ci.imageSharingMode(VK14.VK_SHARING_MODE_EXCLUSIVE);
            }

            LongBuffer pSwapchain = stack.mallocLong(1);
            device.checkVk(
                    KHRSwapchain.vkCreateSwapchainKHR(device.getVkDevice(), ci, null, pSwapchain),
                    new IllegalStateException("Failed to create Swapchain"),
                    HERE
            );

            this.handle = pSwapchain.get(0);

            this.width = extent.width();
            this.height = extent.height();

            createImages(imageUsage, VulkanUtils.vkToFormat(format.format()));

            renderFinished = new VulkanSemaphore[imageCount];
            for (int i = 0; i < renderFinished.length; i++) {
                renderFinished[i] = new VulkanSemaphore(sys);
            }
        }
    }

    private void createImages(EnumSet<ImageUsage> imageUsage, Format format) {
        VkDevice dev = device.getVkDevice();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            IntBuffer pColorImageCount = stack.mallocInt(1);
            KHRSwapchain.vkGetSwapchainImagesKHR(dev, handle, pColorImageCount, null);

            int imageCount = pColorImageCount.get(0);
            LongBuffer pImages = stack.mallocLong(imageCount);
            KHRSwapchain.vkGetSwapchainImagesKHR(dev, handle, pColorImageCount, pImages);

            images = new VulkanTexture[imageCount];

            for (int i = 0; i < imageCount; i++) {
                VulkanTexture image = new VulkanTexture(sys, pImages.get(i),
                        Texture.TextureDesc.builder()
                                .width(width)
                                .height(height)
                                .format(format)
                                .type(TextureType.Tex2D)
                                .usage(imageUsage)
                                .build(),
                        EnumSet.of(ImageAspect.Color));
                image.defaultView(); // Preload the image view

                if (VkeProperties.vulkanNameObjects(sys)) {
                    VulkanUtils.debugName(sys, "Swapchain Image #" + i, image.getHandle(), VK14.VK_OBJECT_TYPE_IMAGE);
                }

                this.images[i] = image;
            }
        }
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    @Override
    public boolean acquireNextImage(Semaphore imageAvailable) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkAcquireNextImageInfoKHR acquireInfo = VkAcquireNextImageInfoKHR.calloc(stack)
                    .sType$Default()
                    .deviceMask(1)
                    .swapchain(handle)
                    .fence(VK14.VK_NULL_HANDLE)
                    .semaphore(((VulkanSemaphore) imageAvailable).getHandle());
            IntBuffer pNextImageIndex = stack.mallocInt(1);

            int err = KHRSwapchain.vkAcquireNextImage2KHR(device.getVkDevice(), acquireInfo, pNextImageIndex);

            if (err == KHRSwapchain.VK_ERROR_OUT_OF_DATE_KHR) {
                recreate();
                return false;
            }

            int a = device.checkVk(
                    err,
                    new IllegalStateException("Failed to acquire image"),
                    HERE
            );

            if (a == VK14.VK_SUCCESS || a == KHRSwapchain.VK_SUBOPTIMAL_KHR) {
                currentImageIndex = pNextImageIndex.get(0);
                return true;
            }
            return false;
        }
    }

    @Override
    public void present(Semaphore renderingFinished) {

    }

    @Override
    public void resize(int width, int height) {

    }

    @Override
    public void setVSync(VSyncMode vsync) {
        if (this.vsync == vsync) return;
        this.vsync = vsync;
        recreate();
    }

    @Override
    public VSyncMode getVSyncMode() {
        return vsync;
    }

    @Override
    public void recreate() {

    }

    @Override
    public void destroy() {

    }

    @Override
    public int currentImageIndex() {
        return currentImageIndex;
    }

    @Override
    public VulkanTexture renderTexture() {
        return images[currentImageIndex];
    }

    @Override
    public VulkanTexture[] allTextures() {
        return images;
    }

    @Override
    public VulkanSemaphore getRenderFinished() {
        return renderFinished[currentImageIndex];
    }

    public long getHandle() {
        return handle;
    }

    public VulkanSurface getSurface() {
        return surface;
    }

    @Override
    public void free() {
        surface.free();
        // TODO: FRee
    }
}
