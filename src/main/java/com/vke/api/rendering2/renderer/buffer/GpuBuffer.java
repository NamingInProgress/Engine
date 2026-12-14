package com.vke.api.rendering2.renderer.buffer;

import com.vke.api.rendering2.renderer.data.BufferUsage;
import com.vke.api.rendering2.renderer.data.MemoryUsage;
import com.vke.utils.io.Disposable;

import java.nio.ByteBuffer;
import java.util.EnumSet;

public interface GpuBuffer extends Disposable {
    record Description(long size, EnumSet<BufferUsage> bufferUsage, EnumSet<MemoryUsage> memoryUsage) {}

    long size();

    void upload(long offset, ByteBuffer data);

    boolean isHostVisible();

    GpuBufferView map(long offset, long size);

    default GpuBufferView map() {
        return map(0L, size());
    }
}
