package com.vke.core.memory;

import org.lwjgl.system.MemoryUtil;

import java.nio.ByteBuffer;

public class voidP implements HeapAllocated<ByteBuffer> {
    private ByteBuffer heapObject;
    private boolean aligned;

    public voidP(ByteBuffer heapObject, boolean aligned) {
        this.heapObject = heapObject;
        this.aligned = aligned;
    }

    public voidP(ByteBuffer heapObject) {
        this.heapObject = heapObject;
    }

    @Override
    public ByteBuffer getHeapObject() {
        return heapObject;
    }

    @Override
    public void free() {
        if (aligned) {
            MemoryUtil.memAlignedFree(heapObject);
        } else {
            MemoryUtil.memFree(heapObject);
        }
    }
}
