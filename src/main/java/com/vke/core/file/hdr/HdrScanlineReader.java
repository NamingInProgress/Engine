package com.vke.core.file.hdr;

import com.vke.core.file.hdr.header.HdrHeader;
import com.vke.core.file.utils.DataUtils;
import com.vke.core.image.Bitmap;

import java.io.BufferedInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class HdrScanlineReader {
    public static Bitmap readBitmap(HdrHeader header, InputStream stream, boolean flipY) throws IOException {
        int w = header.X;
        int h = header.Y;
        HdrBitmap bitmap = new HdrBitmap(w, h, header);

        stream = new BufferedInputStream(stream);

        int outer = header.Yfirst ? h : w;
        int inner = header.Yfirst ? w : h;

        byte[] r = new byte[inner];
        byte[] g = new byte[inner];
        byte[] b = new byte[inner];
        byte[] e = new byte[inner];
        byte[][] planes = {r, g, b, e};
        for (int scanIdx = 0; scanIdx < outer; scanIdx++) {
            decodeScanline(planes, inner, stream);

            for (int colIdx = 0; colIdx < inner; colIdx++) {
                bitmap.setPixelRGB(scanIdx, colIdx, e[colIdx], r[colIdx], g[colIdx], b[colIdx], flipY);
            }
        }

        return bitmap;
    }

    private static void decodeScanline(byte[][] planes, int N, InputStream stream) throws IOException {
        int[] b = DataUtils.readU8N(4, stream);
        boolean normalN = 8 <= N && N <= 32767;
        if (!normalN) {
            readUncompressed(planes, b, N, stream);
            return;
        }

        if (b[0] != 2 || b[1] != 2) {
            readUncompressed(planes, b, N, stream);
            return;
        }

        int encWidth = ((b[2] & 0xFF) << 8) | (b[3] & 0xFF);
        if (encWidth == N) {
            readCompressed(planes, N, stream);
        } else {
            readUncompressed(planes, b, N, stream);
        }
    }

    private static byte[] buffer;
    private static final Object bufferLock = new Object();

    private static void readUncompressed(byte[][] planes, int[] b, int N, InputStream stream) throws IOException {
        planes[0][0] = (byte) b[0];
        planes[1][0] = (byte) b[1];
        planes[2][0] = (byte) b[2];
        planes[3][0] = (byte) b[3];
        int count = (N - 1) * 4;
        synchronized (bufferLock) {
            if (buffer == null || buffer.length < count) {
                buffer = new byte[count];
            }
            stream.readNBytes(buffer, 4, count);
            for (int i = 0; i < N - 1; i++) {
                int base = i * 4;
                planes[0][i] = buffer[base];
                planes[1][i] = buffer[base + 1];
                planes[2][i] = buffer[base + 2];
                planes[3][i] = buffer[base + 3];
            }
        }
    }

    private static void readCompressed(byte[][] planes, int N, InputStream stream) throws IOException {
        DataUtils.enableThrowOnEOF();
        for (int ch = 0; ch < 4; ch++) {
            byte[] dst = planes[ch];
            int pos = 0;
            while (pos < N) {
                int code = DataUtils.readU8(stream);
                if (code > 128) {
                    int count = code - 128;
                    int toCopy = DataUtils.readU8(stream);
                    Arrays.fill(dst, pos, pos + count, (byte) toCopy);
                    pos += count;
                } else {
                    @SuppressWarnings("all")
                    int count = code;
                    stream.readNBytes(dst, pos, count);
                    pos += count;
                }
            }
        }
        DataUtils.popConfig();
    }
}
