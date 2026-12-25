package com.vke.core.rendering2.vulkan.sync;

import com.vke.api.rendering2.renderer.QueueType;
import com.vke.api.window2.Window;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.command.VulkanCmdBuffers;
import com.vke.core.rendering2.vulkan.command.VulkanCommandPool;
import com.vke.utils.io.Disposable;

import java.util.HashMap;

public class VulkanFrame implements Disposable {
    private final VulkanRenderSystem sys;
    public final VulkanFence frameInFlightFence;
    public final VulkanCommandPool pool;
    public final VulkanCmdBuffers buffers;

    public final HashMap<Long, VulkanCmdBuffers> windowBuffers = new HashMap<>();

    public VulkanFrame(VulkanRenderSystem sys) {
        this.sys = sys;
        this.frameInFlightFence = new VulkanFence(sys);
        this.pool = new VulkanCommandPool(sys, QueueType.Graphics);
        this.buffers = new VulkanCmdBuffers(sys, pool);
    }

    public VulkanCmdBuffers getBuffers(Window.WindowId id) {
        return windowBuffers.computeIfAbsent(id.value(), _ -> new VulkanCmdBuffers(sys, pool));
    }

    @Override
    public void free() {
        frameInFlightFence.free();
        for (VulkanCmdBuffers value : windowBuffers.values()) {
            value.free();
        }
        buffers.free();
        pool.free();
    }
}
