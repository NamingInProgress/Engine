package com.vke.api.rendering2.renderer.swapchain;

import com.vke.api.rendering2.renderer.sync.Semaphore;
import com.vke.api.rendering2.renderer.textures.Texture;
import com.vke.utils.io.Disposable;

public interface Swapchain extends Disposable {

    int width();
    int height();

    /**
     * Acquire the next available image from the swapchain
     * @param imageAvailable Semaphore to signal when the image is ready
     * @return True if the operation succeds, false otherwise
     */
    boolean acquireNextImage(Semaphore imageAvailable);

    void present(Semaphore renderingFinished);

    void resize(int width, int height);
    void setVSync(VSyncMode vsync);
    VSyncMode getVSyncMode();
    void recreate();
    void destroy();

    int currentImageIndex();

    Texture renderTexture();
    Texture[] allTextures();

    Semaphore getRenderFinished();
}
