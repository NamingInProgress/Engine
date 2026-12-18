package com.vke.core.rendering.vulkan.sampler;

import com.vke.api.rendering2.renderer.textures.Sampler;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.VK14;
import org.lwjgl.vulkan.VkSamplerCreateInfo;

import java.nio.LongBuffer;
import java.util.Objects;

public class VulkanSampler implements Sampler {

    private final long handle;

    private final VulkanRenderDevice device;

    public VulkanSampler(VulkanRenderSystem ctx, SamplerDesc desc) {
        this.device = ctx.device();

        try (MemoryStack stack = MemoryStack.stackPush()) {

            VkSamplerCreateInfo info = VkSamplerCreateInfo.calloc(stack)
                    .sType$Default()
                    .magFilter(desc.magFilter().getIntVal())
                    .minFilter(desc.minFilter().getIntVal())
                    .addressModeU(desc.U().getIntVal())
                    .addressModeV(desc.V().getIntVal())
                    .addressModeW(desc.W().getIntVal())
                    .minLod(0.0f)
                    .maxLod(VK14.VK_LOD_CLAMP_NONE)
                    .borderColor(VK14.VK_BORDER_COLOR_FLOAT_OPAQUE_BLACK);

            if (desc.mipmapFilter() != null) {
                info.mipmapMode(desc.mipmapFilter().getIntVal());
            }

            if (desc.compareOp() != null) {
                info.compareEnable(true);
                info.compareOp(desc.compareOp().getIntVal());
            }

            LongBuffer pSampler = stack.mallocLong(1);
            VK14.vkCreateSampler(device.getVkDevice(), info, null, pSampler);
            this.handle = pSampler.get(0);
        }
    }

    public long getHandle() {
        return this.handle;
    }

    @Override
    public void free() {
        VK14.vkDestroySampler(device.getVkDevice(), handle, null);
    }

    @Override
    public boolean equals(Object o) {
        if (o == null || getClass() != o.getClass()) return false;
        VulkanSampler that = (VulkanSampler) o;
        return handle == that.handle;
    }

    @Override
    public int hashCode() {
        return Objects.hashCode(handle);
    }
}
