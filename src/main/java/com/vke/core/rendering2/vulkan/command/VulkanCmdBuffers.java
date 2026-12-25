package com.vke.core.rendering2.vulkan.command;

import com.vke.api.assets.AssetHandle;
import com.vke.api.rendering.abstraction.renderer.pipeline.Pipeline;
import com.vke.api.rendering2.renderer.buffer.GpuBuffer;
import com.vke.api.rendering2.renderer.commands.CommandBuffer;
import com.vke.api.rendering2.renderer.commands.CommandBufferLevel;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.VulkanUtils;
import com.vke.core.rendering2.vulkan.device.VulkanRenderDevice;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;

public class VulkanCmdBuffers implements CommandBuffer {
    private static final String HERE = "VulkanCmdBuffers";

    private final VulkanRenderDevice device;
    private final VkCommandBuffer vk;
    private final long pool;

    private float vx, vy, vw, vh, vminDepth, vmaxDepth;
    private int sx, sy, sw, sh;

    private boolean recording, rendering;

    public VulkanCmdBuffers(VulkanRenderSystem sys, VulkanCommandPool pool) {
        this(sys, pool, CommandBufferLevel.Primary);
    }

    public VulkanCmdBuffers(VulkanRenderSystem sys, VulkanCommandPool pool, CommandBufferLevel level) {
        this.device = sys.device();
        this.pool = pool.getHandle();

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandBufferAllocateInfo ai = VkCommandBufferAllocateInfo.calloc(stack)
                    .sType$Default()
                    .commandPool(this.pool)
                    .level(VulkanUtils.commandBufferLevelToVk(level))
                    .commandBufferCount(1);

            PointerBuffer pBuffer = stack.mallocPointer(1);

            device.checkVk(
                    VK14.vkAllocateCommandBuffers(device.getVkDevice(), ai, pBuffer),
                    new IllegalStateException("Failed to create command buffer"),
                    HERE
            );

            this.vk = new VkCommandBuffer(pBuffer.get(0), device.getVkDevice());
        }
    }

    public void imageTransition(VulkanImageBarrier[] barriers) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkImageMemoryBarrier2.Buffer buf = VkImageMemoryBarrier2.calloc(barriers.length, stack);

            for (int i = 0; i < barriers.length; i++) {
                VulkanImageBarrier barrier = barriers[i];
                buf.get(i)
                        .sType$Default()
                        .srcStageMask(barrier.barrier().srcStage())
                        .srcAccessMask(barrier.barrier().srcAccess())
                        .dstStageMask(barrier.barrier().dstStage())
                        .dstAccessMask(barrier.barrier().dstAccess())
                        .oldLayout(VulkanUtils.imageLayoutToVk(barrier.oldState().layout()))
                        .newLayout(VulkanUtils.imageLayoutToVk(barrier.newState().layout()))
                        .srcQueueFamilyIndex(barrier.barrier().srcQueueFamily())
                        .dstQueueFamilyIndex(barrier.barrier().dstQueueFamily())
                        .image(barrier.texture())
                        .subresourceRange((sr) -> {
                            sr.aspectMask(VulkanUtils.getAspectMask(barrier.aspect()));
                            sr.baseMipLevel(barrier.baseMip());
                            sr.levelCount(barrier.mipCount());
                            sr.baseArrayLayer(barrier.baseLayer());
                            sr.layerCount(barrier.arrayLayers());
                        });
            }

            VkDependencyInfo dependencyInfo = VkDependencyInfo.calloc(stack)
                    .sType$Default()
                    .pImageMemoryBarriers(buf);

            VK14.vkCmdPipelineBarrier2(vk, dependencyInfo);
        }
    }

    @Override
    public boolean isRecording() {
        return recording;
    }

    @Override
    public boolean isRendering() {
        return rendering;
    }

    @Override
    public void begin() {
        if (recording) throw new IllegalStateException("Tried to begin VulkanCmdBuffer recording while already recording");

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkCommandBufferBeginInfo bi = VkCommandBufferBeginInfo.calloc(stack)
                    .sType$Default()
                    .flags(VK14.VK_COMMAND_BUFFER_USAGE_ONE_TIME_SUBMIT_BIT);
            VK14.vkBeginCommandBuffer(vk, bi);
        }
        this.recording = true;
    }

    @Override
    public void end() {
        if (rendering) throw new IllegalStateException("Tried to end VulkanCmdBuffer recording while in rendering mode");
        if (!recording) throw new IllegalStateException("Tried to end VulkanCmdBuffer recording while it was not recording");

        VK14.vkEndCommandBuffer(vk);
        this.recording = false;
    }

    @Override
    public void beginRendering() {

    }

    @Override
    public void endRendering() {

    }

    @Override
    public void reset() {
        VK14.vkResetCommandBuffer(vk, 0);
    }

    @Override
    public void bindPipeline(AssetHandle<Pipeline> pipeline) {

    }

    @Override
    public void setPushConstants(AssetHandle<Pipeline> pipeline) {

    }

    @Override
    public void bindDescriptorSets(AssetHandle<Pipeline> pipeline) {

    }

    @Override
    public void setScissor(int x, int y, int width, int height) {
        if (sx == x && sy == y && sw == width && sh == height) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkRect2D.Buffer buf = VkRect2D.calloc(1, stack);
            buf.get(0)
                    .offset((o) -> o.set(x, y))
                    .extent((e) -> e.set(width, height));

            VK14.vkCmdSetScissor(vk, 0, buf);
            sx = x;
            sy = y;
            sw = width;
            sh = height;
        }
    }

    @Override
    public void setViewport(float x, float y, float width, float height, float minDepth, float maxDepth) {
        if (vx == x && vy == y && vw == width && vh == height && vminDepth == minDepth && vmaxDepth == maxDepth) return;

        try (MemoryStack stack = MemoryStack.stackPush()) {
            // TODO: Figure out the fuckass vulkan NDC inversion
            VkViewport.Buffer buf = VkViewport.calloc(1, stack);
            buf.get(0)
                    .set(x, y, width, height, minDepth, maxDepth);

            VK14.vkCmdSetViewport(vk, 0, buf);
            vx = x;
            vy = y;
            vw = width;
            vh = height;
            vminDepth = minDepth;
            vmaxDepth = maxDepth;
        }
    }

    @Override
    public void draw(int vertexCount, int instanceCount, int firstVertex, int firstInstance) {
        VK14.vkCmdDraw(vk, vertexCount, instanceCount, firstVertex, firstInstance);
    }

    @Override
    public void drawIndexed(int indexCount, int instanceCount, int firstIndex, int vertexOffset, int firstInstance) {
        VK14.vkCmdDrawIndexed(vk, indexCount, instanceCount, firstIndex, vertexOffset, firstInstance);
    }

    @Override
    public void bindVBO(GpuBuffer vbo) {

    }

    @Override
    public void bindIBO(GpuBuffer ibo) {

    }

    public VkCommandBuffer getHandle() {
        return vk;
    }

    @Override
    public void free() {
        VK14.vkFreeCommandBuffers(device.getVkDevice(), pool, vk);
    }
}
