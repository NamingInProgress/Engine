package com.vke.core.rendering2.vulkan.buffer;

import com.vke.api.rendering2.renderer.buffer.GpuBufferView;
import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public class VulkanGpuBufferView implements GpuBufferView {

    private final VulkanGpuBuffer parent;
    private final long data;
    private final long size;

    public VulkanGpuBufferView(VulkanGpuBuffer buf, long data, long size) {
        this.parent = buf;
        this.data = data;
        this.size = size;
    }

    @Override
    public long data() {
        return data;
    }

    @Override
    public long size() {
        return this.size;
    }

    @Override
    public ByteBuffer slice(long offset, int size) {
        if (offset > this.size) throw new OutOfMemoryError();
        return MemoryUtil.memByteBuffer(data + offset, size);
    }

    @Override
    public void close() {
        parent.unmap();
    }
}
