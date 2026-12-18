package com.vke.api.rendering2.renderer.swapchain;

import com.vke.api.rendering2.renderer.sync.Semaphore;
import com.vke.api.rendering2.renderer.textures.Texture;
import com.vke.utils.io.Disposable;

public interface Swapchain extends Disposable {

    int width();
    int height();

    int acquireNextImage(Semaphore imageAvailable);

    void present(Semaphore renderingFinished);

    void resize(int width, int height);
    void setVSync(VSyncMode vsync);
    VSyncMode getVSyncMode();
    void recreate();
    void destroy();

    int currentImageIndex();

    Texture renderTexture();
    Texture[] allTextures();

}
