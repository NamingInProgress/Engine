package com.vke.api.rendering2.renderer.sync;

import com.vke.utils.io.Disposable;

public interface Fence extends Disposable {

    boolean isSignaled();

    int waitForFence();
    void reset();

    /**
     *
     * @param timeout The timeout in nanoseconds
     * @return False if the request timed out. True otherwise
     */
    int waitForFence(long timeout);

}
