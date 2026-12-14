package com.vke.api.rendering2.renderer;

import com.vke.utils.io.Disposable;

import java.util.ArrayList;

public class RenderAllocator implements Disposable {
    private final ArrayList<Disposable> freeQueue = new ArrayList<>();

    public <T extends Disposable> T allocate(T disposable) {
        freeQueue.add(disposable);
        return disposable;
    }

    @Override
    public void free() {
        for (Disposable disposable : freeQueue) {
            disposable.free();
        }
    }
}
