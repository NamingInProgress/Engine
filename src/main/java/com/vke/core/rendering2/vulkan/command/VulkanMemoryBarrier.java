package com.vke.core.rendering2.vulkan.command;

import com.vke.api.rendering2.renderer.sync.AccessType;
import com.vke.api.rendering2.renderer.sync.PipelineStage;
import com.vke.core.rendering2.vulkan.VulkanUtils;
import org.lwjgl.vulkan.VK14;

import java.util.EnumSet;

public record VulkanMemoryBarrier(long srcStage, long dstStage, long srcAccess, long dstAccess, int srcQueueFamily, int dstQueueFamily) {
    public VulkanMemoryBarrier(long srcStage, long dstStage, long srcAccess, long dstAccess) {
        this(srcStage, dstStage, srcAccess, dstAccess, VK14.VK_QUEUE_FAMILY_IGNORED, VK14.VK_QUEUE_FAMILY_IGNORED);
    }

    public VulkanMemoryBarrier(EnumSet<PipelineStage> srcState, EnumSet<PipelineStage> dstState,
                               EnumSet<AccessType> srcAccess, EnumSet<AccessType> dstAccess,
                               int srcQueueFamily, int dstQueueFamily) {
        this(VulkanUtils.getPipelineStageFlags(srcState), VulkanUtils.getPipelineStageFlags(dstState),
                VulkanUtils.getAccessTypeFlags(srcAccess), VulkanUtils.getAccessTypeFlags(dstAccess),
                srcQueueFamily, dstQueueFamily);
    }

    public VulkanMemoryBarrier(EnumSet<PipelineStage> srcState, EnumSet<PipelineStage> dstState,
                               EnumSet<AccessType> srcAccess, EnumSet<AccessType> dstAccess) {
        this(srcState, dstState, srcAccess, dstAccess, VK14.VK_QUEUE_FAMILY_IGNORED, VK14.VK_QUEUE_FAMILY_IGNORED);
    }
}
