package com.vke.core.file.hdr;

import com.vke.api.rendering.abstraction.renderer.enums.texture.Format;
import com.vke.core.file.hdr.header.HdrHeader;
import com.vke.core.image.Bitmap;
import com.vke.utils.exception.Unreachable;

import java.nio.ByteBuffer;

public class HdrBitmap implements Bitmap {
    private final int width;
    private final int height;
    private final HdrHeader header;
    private final float invExposure;
    private final float scale_r, scale_g, scale_b;

    private final byte[] rgba_f32_bytes;

    public HdrBitmap(int width, int height, HdrHeader header) {
        this.width = width;
        this.height = height;
        this.header = header;
        this.rgba_f32_bytes = new byte[width * height * pixelStride()];
        if (header.exposure > 0.0f && Float.isFinite(header.exposure)) {
            this.invExposure = 1.0f / header.exposure;
        } else {
            this.invExposure = 1.0f;
        }
        this.scale_r = header.sr * invExposure;
        this.scale_g = header.sg * invExposure;
        this.scale_b = header.sb * invExposure;
    }

    @Override
    public Format dataFormat() {
        return Format.RGBA32F; //maybe use f32 here idk
    }

    @Override
    public int width() {
        return width;
    }

    @Override
    public int height() {
        return height;
    }

    @Override
    public boolean hasAlphaChannel() {
        return true;
    }

    @Override
    public int pixelStride() {
        return 4 * 4;
    }

    @Override
    public void uploadIntoBytebuffer(ByteBuffer buffer) {
        buffer.put(rgba_f32_bytes);
    }

    //based on the default -y +x
    private int mapIndex(int scanIdx, int colIdx, boolean flipY) {
        int x;
        int y;

        if (header.Yfirst) {
            y = switch (header.coordSystem) {
                case NYPX, NYNX -> scanIdx;
                case PYPX, PYNX -> (height - 1) - scanIdx;
                default -> throw new Unreachable();
            };
            x = switch (header.coordSystem) {
                case NYPX, PYPX -> colIdx;
                case NYNX, PYNX -> (width - 1) - colIdx;
                default -> throw new Unreachable();
            };
        } else {
            x = switch (header.coordSystem) {
                case PXNY, PXPY -> scanIdx;
                case NXNY, NXPY -> (width - 1) - scanIdx;
                default -> throw new Unreachable();
            };
            y = switch (header.coordSystem) {
                case PXNY, NXNY -> colIdx;
                case PXPY, NXPY -> (height - 1) - colIdx;
                default -> throw new Unreachable();
            };
        }

        if (flipY) {
            y = (height - 1) - y;
        }

        return x + y * width;
    }

    private static final int F32_0 = Float.floatToIntBits(0);
    private static final int F32_1 = Float.floatToIntBits(1);

    private int createFloatingChannel(byte exp, byte channel, float scale) {
        int e = exp & 0xFF;
        int c = channel & 0xFF;
        if (e == 0) {
            return F32_0;
        }
        double value = Math.scalb((c + 0.5f) / 256.0f, e - 128) * scale;
        return Float.floatToIntBits((float) value);
    }

    private void storeF32(int f32, int at) {
        rgba_f32_bytes[at] = (byte) (f32 & 0xFF);
        rgba_f32_bytes[at + 1] = (byte) ((f32 >> 8) & 0xFF);
        rgba_f32_bytes[at + 2] = (byte) ((f32 >> 16) & 0xFF);
        rgba_f32_bytes[at + 3] = (byte) ((f32 >> 24) & 0xFF);
    }

    public void setPixelRGB(int scanIdx, int colIdx, byte exp, byte r, byte g, byte b, boolean flipY) {
        int sr = createFloatingChannel(exp, r, scale_r);
        int sg = createFloatingChannel(exp, g, scale_g);
        int sb = createFloatingChannel(exp, b, scale_b);
        int actual = mapIndex(scanIdx, colIdx, flipY) * pixelStride();
        storeF32(sr, actual);
        storeF32(sg, actual + 4);
        storeF32(sb, actual + 8);
        storeF32(F32_1, actual + 12);
    }
}
