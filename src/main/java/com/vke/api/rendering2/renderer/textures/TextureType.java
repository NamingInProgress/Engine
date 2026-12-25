package com.vke.api.rendering2.renderer.textures;

public enum TextureType {
    Tex1D,
    Tex2D,
    Tex3D;

    public ImageViewType defaultImageViewType() {
        return switch (this) {
            case Tex1D -> ImageViewType.Tex1D;
            case Tex2D -> ImageViewType.Tex2D;
            case Tex3D -> ImageViewType.Tex3D;
        };
    }
}
