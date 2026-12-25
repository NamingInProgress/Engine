package com.vke.api.rendering2.renderer.textures;

import com.vke.api.rendering2.renderer.Format;
import com.vke.utils.io.Disposable;

import java.util.EnumSet;

public interface ImageView extends Disposable {
    record Description(ImageViewType type, Format format, int baseMip, int mipCount, int baseLayer, int layerCount, EnumSet<ImageAspect> aspect) {}

    class DescriptionBuilder {
        private ImageViewType type;
        private Format format;

        private int baseMip = 0, mipCount = -1;
        private int baseLayer = 0, layerCount = -1;

        private EnumSet<ImageAspect> aspect;

        // region Builder Setters
        public DescriptionBuilder type(ImageViewType type) {
            this.type = type;
            return this;
        }

        public DescriptionBuilder format(Format format) {
            this.format = format;
            return this;
        }

        public DescriptionBuilder baseMip(int baseMip) {
            this.baseMip = baseMip;
            return this;
        }

        public DescriptionBuilder mipCount(int mipCount) {
            this.mipCount = mipCount;
            return this;
        }

        public DescriptionBuilder baseLayer(int baseLayer) {
            this.baseLayer = baseLayer;
            return this;
        }

        public DescriptionBuilder layerCount(int layerCount) {
            this.layerCount = layerCount;
            return this;
        }

        public DescriptionBuilder aspect(EnumSet<ImageAspect> aspect) {
            this.aspect = aspect;
            return this;
        }
        // endregion

        public Description build(Texture parent) {
            return new Description(
                    type == null ? parent.description().type().defaultImageViewType() : type,
                    format == null ? parent.format() : format,
                    baseMip, mipCount,
                    baseLayer, layerCount,
                    aspect
            );
        }
    }

    default ImageViewType type() { return description().type; }

    default int baseMipLevel() { return description().baseMip; }
    default int mipLevelCount() { return description().mipCount; }

    default int baseArrayLayer() { return description().baseLayer; }
    default int arrayLayerCount() { return description().layerCount; }

    default Format format() { return description().format; }

    default EnumSet<ImageAspect> aspect() { return description().aspect; }

    Description description();
}
