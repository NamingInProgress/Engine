package com.vke.core.file.hdr;

import com.vke.core.file.hdr.header.HdrHeader;
import com.vke.core.file.utils.DataUtils;
import com.vke.core.image.Bitmap;

import java.io.IOException;
import java.io.InputStream;

public class HdrScanlineReader {
    public static Bitmap readBitmap(HdrHeader header, InputStream stream, boolean flipY) throws IOException {
        int w = header.X;
        int h = header.Y;
        HdrBitmap bitmap = new HdrBitmap(w, h, header);

        int outer = header.Yfirst ? h : w;
        int inner = header.Yfirst ? w : h;

        byte[] scanline = new byte[inner * 4];
        for (int scanIdx = 0; scanIdx < outer; scanIdx++) {
            decodeScanline(scanline, inner, stream);

            for (int colIdx = 0; colIdx < inner; colIdx++) {
                int base = colIdx * 4;
                byte r = scanline[base];
                byte g = scanline[base + 1];
                byte b = scanline[base + 2];
                byte exp = scanline[base + 3];
                bitmap.setPixelRGB(scanIdx, colIdx, exp, r, g, b, flipY);
            }
        }

        return bitmap;
    }

    private static void decodeScanline(byte[] scanline, int N, InputStream stream) throws IOException {
        int[] b = DataUtils.readU8N(4, stream);
        boolean normalN = 8 <= N && N <= 32767;
        if (!normalN) {
            readUncompressed(scanline, b, N, stream);
            return;
        }

        if (b[0] != 2 || b[1] != 2) {
            readUncompressed(scanline, b, N, stream);
            return;
        }

        int encWidth = ((b[2] & 0xFF) << 8) | (b[3] & 0xFF);
        if (encWidth == N) {
            readCompressed(scanline, N, stream);
        } else {
            readUncompressed(scanline, b, N, stream);
        }
    }

    private static void readUncompressed(byte[] scanline, int[] b, int N, InputStream stream) throws IOException {
        scanline[0] = (byte) b[0];
        scanline[1] = (byte) b[1];
        scanline[2] = (byte) b[2];
        scanline[3] = (byte) b[3];
        stream.readNBytes(scanline, 4, (N - 1) * 4);
    }

    private static void readCompressed(byte[] scanline, int N, InputStream stream) throws IOException {
        DataUtils.enableThrowOnEOF();
        for (int ch = 0; ch < 4; ch++) {
            int pos = 0;
            while (pos < N) {
                int code = DataUtils.readU8(stream);
                if (code > 128) {
                    int count = code - 128;
                    int toCopy = DataUtils.readU8(stream);
                    for (int i = 0; i < count; i++) {
                        scanline[pos * 4 + i * 4 + ch] = (byte) toCopy;
                    }
                    pos += count;
                } else {
                    @SuppressWarnings("all")
                    int count = code;
                    byte[] buf = new byte[count];
                    stream.readNBytes(buf, 0, count);
                    for (int i = 0; i < count; i++) {
                        scanline[pos * 4 + i * 4 + ch] = buf[i];
                    }
                    pos += count;
                }
            }
        }
        DataUtils.popConfig();
    }
}
