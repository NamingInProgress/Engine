package com.vke.api.rendering.abstraction.draw;

import com.vke.api.rendering2.renderer.textures.Texture;

public interface QuadTexture {
    /**
     * Used to get the U, V, TEXTURE_WIDTH and TEXTURE_HEIGHT of a QuadTexture
     * @return Float Array, the components must be in the following format: U, V, TEXTURE_WIDTH, TEXTURE_HEIGHT
     */
    float[] uvFor(); // u, v, texWidth (uv space), texHeight (uv space)
    Texture texture();
}
