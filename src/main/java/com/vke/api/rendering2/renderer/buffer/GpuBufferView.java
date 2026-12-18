package com.vke.api.rendering2.renderer.buffer;

import java.nio.ByteBuffer;

public interface GpuBufferView extends AutoCloseable {
    long data();
    long size();

    /**
     * The ByteBuffer returned by this method can not be freed. Doing so will result in immediate expulsion.
     * @param offset Offset from the beggining of the mapped GPU memory.
     * @param size The size of the allocation
     * @return A slice of the mapped GPU memory.
     */
    ByteBuffer slice(long offset, int size);

    @Override
    void close();
}
