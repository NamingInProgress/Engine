package com.vke.api.rendering2.renderer.buffer;

import java.nio.ByteBuffer;

public interface GpuBufferView extends AutoCloseable {
    ByteBuffer data();
}
