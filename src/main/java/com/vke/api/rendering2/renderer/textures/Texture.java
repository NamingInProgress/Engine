package com.vke.api.rendering2.renderer.textures;

import com.vke.api.rendering.abstraction.draw.QuadTexture;
import com.vke.api.rendering2.renderer.Format;
import com.vke.api.rendering.abstraction.renderer.data.CommandBuffer;
import com.vke.api.rendering2.renderer.data.MemoryUsage;
import com.vke.core.image.Bitmap;
import com.vke.utils.io.Disposable;

import java.util.EnumSet;

public interface Texture extends Disposable, QuadTexture {
    float[] DEFAULT_UVWH = new float[]{ 0, 0, 1, 1 };

    record TextureDesc(int width, int height, int depth, int mipLevels, int arrayLayers,
                       Format format, EnumSet<ImageUsage> usage, SampleCount samples, TextureType type,
                       EnumSet<MemoryUsage> memUsage, ImageTiling tiling, boolean generateMips, boolean cubeMap) {

        public static TextureDescBuilder builder() { return new TextureDescBuilder(); }
    }

    class TextureDescBuilder {
        private int width, height, depth = 1;
        private int mipLevels = 1;
        private int arrayLayers = 1;

        private SampleCount samples = SampleCount.X1;
        private EnumSet<MemoryUsage> memUsage = EnumSet.of(MemoryUsage.GpuOnly);
        private ImageTiling tiling = ImageTiling.Optimal;

        private boolean generateMips, cubeMap;

        private Format format;
        private EnumSet<ImageUsage> usage;
        private TextureType type;

        public TextureDesc build() {
            if (width == 0 || height == 0 || format == null || usage == null || type == null) {
                throw new IllegalStateException("Missing required fields on texture description (width, height, format, usage and type)");
            }
            return new TextureDesc(width, height, depth, mipLevels, arrayLayers, format, usage, samples, type, memUsage, tiling, generateMips, cubeMap);
        }

        // region Builder Methods
        public TextureDescBuilder width(int width) {
            this.width = width;
            return this;
        }

        public TextureDescBuilder height(int height) {
            this.height = height;
            return this;
        }

        public TextureDescBuilder depth(int depth) {
            this.depth = depth;
            return this;
        }

        public TextureDescBuilder mipLevels(int mipLevels) {
            this.mipLevels = mipLevels;
            return this;
        }

        public TextureDescBuilder arrayLayers(int arrayLayers) {
            this.arrayLayers = arrayLayers;
            return this;
        }

        public TextureDescBuilder samples(SampleCount samples) {
            this.samples = samples;
            return this;
        }

        public TextureDescBuilder memUsage(EnumSet<MemoryUsage> memUsage) {
            this.memUsage = memUsage;
            return this;
        }

        public TextureDescBuilder tiling(ImageTiling tiling) {
            this.tiling = tiling;
            return this;
        }

        public TextureDescBuilder generateMips(boolean generateMips) {
            this.generateMips = generateMips;
            return this;
        }

        public TextureDescBuilder cubeMap(boolean cubeMap) {
            this.cubeMap = cubeMap;
            return this;
        }

        public TextureDescBuilder format(Format format) {
            this.format = format;
            return this;
        }

        public TextureDescBuilder usage(EnumSet<ImageUsage> usage) {
            this.usage = usage;
            return this;
        }

        public TextureDescBuilder type(TextureType type) {
            this.type = type;
            return this;
        }
        // endregion
    }

    default int width() { return description().width; }
    default int height() { return description().height; }
    default int depth() { return description().depth; }

    default int width(int mip) { return (int) (description().width / Math.pow(2, mip)); }
    default int height(int mip) { return (int) (description().height / Math.pow(2, mip)); }
    default int depth(int mip) { return (int) (description().depth / Math.pow(2, mip)); }

    default int mipLevels() { return description().mipLevels; }
    default int arrayLayers() { return description().arrayLayers; }

    default Format format() { return description().format; }

    void useInShader();
    void useInShader(CommandBuffer cmd);

    Texture upload(Bitmap pixels);

    ImageView defaultView();
    ImageView getView(ImageView.DescriptionBuilder description);
    ImageView getViewManaged(ImageView.DescriptionBuilder description);

    TextureDesc description();

    @Override
    default float[] uvFor() {
        return DEFAULT_UVWH;
    }

    @Override
    default Texture texture() {
        return this;
    }
}
