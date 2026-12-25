package com.vke.core.rendering2.vulkan.texture;

import com.vke.api.rendering.abstraction.renderer.data.CommandBuffer;
import com.vke.api.rendering2.renderer.textures.*;
import com.vke.core.image.Bitmap;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.VulkanUtils;
import com.vke.core.rendering2.vulkan.command.VulkanCmdBuffers;
import com.vke.core.rendering2.vulkan.command.VulkanImageBarrier;
import com.vke.core.rendering2.vulkan.command.VulkanMemoryBarrier;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.util.vma.Vma;
import org.lwjgl.util.vma.VmaAllocationCreateInfo;
import org.lwjgl.vulkan.VK14;
import org.lwjgl.vulkan.VkImageCreateInfo;

import java.nio.LongBuffer;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Objects;

public class VulkanTexture implements Texture {

    private static final String HERE = "VulkanTexture";

    private final VulkanRenderSystem sys;
    private final VulkanRenderDevice device;
    private final TextureDesc desc;

    /** An allocation equal to 0 means, that the image is not owned by us, therefore we shall not free it */
    private final long handle, allocation;

    private final EnumSet<ImageAspect> aspect;

    private final ImageState state[];

    private final HashMap<ImageView.Description, VulkanImageView> managedViews = new HashMap<>();
    private VulkanImageView defaultView;

    public VulkanTexture(VulkanRenderSystem sys, long handle, TextureDesc desc, EnumSet<ImageAspect> aspect) {
        this.sys = sys;
        this.device = sys.device();
        this.desc = desc;

        this.handle = handle;
        this.allocation = 0;

        this.aspect = aspect;

        this.state = new ImageState[desc.mipLevels() * desc.arrayLayers()];
        Arrays.fill(state, ImageState.Undefined);
    }

    public VulkanTexture(VulkanRenderSystem sys, TextureDesc desc) {
        this.sys = sys;
        this.device = sys.device();
        this.desc = desc;

        this.aspect = VulkanUtils.aspectFromFormat(desc.format());

        this.state = new ImageState[desc.mipLevels() * desc.arrayLayers()];
        Arrays.fill(state, ImageState.Undefined);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkImageCreateInfo ci = VkImageCreateInfo.calloc(stack)
                    .sType$Default()
                    .imageType(VulkanUtils.textureTypeToVk(desc.type()))
                    .format(VulkanUtils.formatToVk(desc.format()))
                    .extent((ext) -> ext.set(desc.width(), desc.height(), desc.depth()))
                    .mipLevels(desc.mipLevels())
                    .arrayLayers(desc.arrayLayers())
                    .samples(VulkanUtils.sampleCountToVk(desc.samples()))
                    .tiling(VulkanUtils.imageTilingToVk(desc.tiling()))
                    .usage(VulkanUtils.getImageUsageFlags(desc.usage()))
                    .sharingMode(VK14.VK_SHARING_MODE_EXCLUSIVE);

            if (desc.cubeMap())
                ci.flags(VK14.VK_IMAGE_CREATE_CUBE_COMPATIBLE_BIT);

            VmaAllocationCreateInfo allocInfo = VmaAllocationCreateInfo.calloc(stack)
                    .usage(VulkanUtils.getVmaMemoryUsageFlags(desc.memUsage()))
                    .requiredFlags(VK14.VK_MEMORY_PROPERTY_DEVICE_LOCAL_BIT);

            LongBuffer pImage = stack.mallocLong(1);
            PointerBuffer pAllocation = stack.mallocPointer(1);

            device.checkVk(
                    Vma.vmaCreateImage(device.getVmaAllocator(), ci, allocInfo, pImage, pAllocation, null),
                    new IllegalStateException("Failed to create VulkanTexture"),
                    HERE
            );

            this.handle = pImage.get(0);
            this.allocation = pAllocation.get(0);
        }
    }

    @Override
    public void useInShader() {

    }

    @Override
    public void useInShader(CommandBuffer cmd) {

    }

    public void transition(VulkanCmdBuffers cmd, ImageState newState) {
        transition(cmd, newState, 0, desc.mipLevels(), 0, desc.arrayLayers());
    }

    public void transition(VulkanCmdBuffers cmd, ImageState newState, int baseMip, int mipCount) {
        transition(cmd, newState, baseMip, mipCount, 0, desc.arrayLayers());
    }

    public void transition(VulkanCmdBuffers cmd, ImageState newState, int baseMip, int mipCount, int baseLayer, int arrayLayers) {
        // TODO: Fix this + consider not making java objects at all
        cmd.imageTransition(new VulkanImageBarrier[]{
                new VulkanImageBarrier(this.handle, state[0], newState, baseMip, mipCount, baseLayer, arrayLayers, aspect)
        });
        state[0] = newState;
    }

    @Override
    public Texture upload(Bitmap pixels) {
        return null;
    }

    @Override
    public ImageView defaultView() {
        if (defaultView != null) return defaultView;
        var d = new ImageView.Description(
                desc.type().defaultImageViewType(),
                format(),
                0,
                desc.mipLevels(),
                0,
                desc.arrayLayers(),
                aspect
        );
        this.defaultView = new VulkanImageView(sys, d);
        this.managedViews.put(d, defaultView);
        return defaultView;
    }

    @Override
    public ImageView getView(ImageView.DescriptionBuilder description) {
        return new VulkanImageView(sys, description.build(this));
    }

    @Override
    public ImageView getViewManaged(ImageView.DescriptionBuilder description) {
        var built = description.build(this);
        return managedViews.computeIfAbsent(built, b -> new VulkanImageView(sys, b));
    }

    @Override
    public TextureDesc description() {
        return desc;
    }

    public long getHandle() {
        return handle;
    }

    @Override
    public void free() {
        for (VulkanImageView view : managedViews.values()) {
            view.free();
        }
        if (allocation != 0) {
            Vma.vmaDestroyImage(device.getVmaAllocator(), handle, allocation);
        }
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        VulkanTexture that = (VulkanTexture) o;
        return handle == that.handle && allocation == that.allocation && Objects.equals(desc, that.desc);
    }

    @Override
    public int hashCode() {
        return Objects.hash(desc, handle, allocation);
    }
}
