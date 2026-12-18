package com.vke.api.rendering2.renderer.sync;

import com.vke.utils.io.Disposable;

public interface Semaphore extends Disposable {
    SemaphoreType getType();
}
