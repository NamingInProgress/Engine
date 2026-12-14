package com.vke.api.rendering2.renderer;

import com.vke.api.rendering.pbr.Material;
import com.vke.api.rendering2.ByteEncoder;
import com.vke.api.rendering2.renderer.textures.Texture;
import org.jetbrains.annotations.Nullable;

public interface RenderingEncoder extends ByteEncoder {
    void sampler2D(@Nullable Texture texture);
    void material(@Nullable Material material);
}
