package com.vke.api.rendering2.vulkan;

import com.vke.api.rendering.abstraction.renderer.IntEnum;
import org.lwjgl.vulkan.KHRVideoDecodeQueue;
import org.lwjgl.vulkan.KHRVideoEncodeQueue;
import org.lwjgl.vulkan.NVOpticalFlow;
import org.lwjgl.vulkan.VK14;

public enum VkQueueType implements IntEnum {
    Graphics(VK14.VK_QUEUE_GRAPHICS_BIT),
    Compute(VK14.VK_QUEUE_COMPUTE_BIT),
    Transfer(VK14.VK_QUEUE_TRANSFER_BIT),
    SparseBinding(VK14.VK_QUEUE_SPARSE_BINDING_BIT),
    Protected(VK14.VK_QUEUE_PROTECTED_BIT),
    VideoDecode(KHRVideoDecodeQueue.VK_QUEUE_VIDEO_DECODE_BIT_KHR),
    VideoEncode(KHRVideoEncodeQueue.VK_QUEUE_VIDEO_ENCODE_BIT_KHR),
    OpticalFlowNV(NVOpticalFlow.VK_QUEUE_OPTICAL_FLOW_BIT_NV);

    private final int vkHandle;

    VkQueueType(int vkHandle) {
        this.vkHandle = vkHandle;
    }

    @Override
    public int getIntVal() {
        return vkHandle;
    }

    @Override
    public boolean areTheIntegersSorted() {
        return true;
    }
}
