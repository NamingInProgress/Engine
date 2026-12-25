package com.vke.api.rendering.abstraction.renderer.data;

/**
 * Manages the currently registered textures in the global uniform array on the GPU.<br><br>
 * The removeTexture function MUST wait for at least framesInFlight time before removing the texture from the GPU,
 * to make sure the renderer is done with using it.
 */
public interface TextureManager {
    int registerTexture(Texture tex);
    int texture(Texture tex);
    void removeTexture(Texture tex);
}
