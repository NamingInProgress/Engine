package com.vke.core.rendering2.vulkan.device;

import com.vke.api.rendering2.vulkan.VkQueueType;
import org.lwjgl.vulkan.VkQueue;

public class VulkanQueue {
    private final VkQueue queue;
    private final int familyIndex;
    private final VkQueueType queueType;

    public VulkanQueue(VkQueue queue, int familyIndex, VkQueueType queueType) {
        this.queue = queue;
        this.familyIndex = familyIndex;
        this.queueType = queueType;
    }

    public VkQueue getQueue() { return queue; }
    public int getFamilyIndex() { return familyIndex; }
    public VkQueueType getQueueType() { return queueType; }

    @Override
    public boolean equals(Object other) {
        if (!(other instanceof VulkanQueue q)) return false;
        return this.familyIndex == q.familyIndex;
    }
}
