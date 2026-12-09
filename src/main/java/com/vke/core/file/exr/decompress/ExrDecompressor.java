package com.vke.core.file.exr.decompress;

import java.io.IOException;
import java.io.InputStream;

public interface ExrDecompressor {
    void decompress(InputStream stream, byte[] dst, int start, int length, boolean disableChecksums) throws IOException;

    default void predictAndReorderDefault(byte[] in, byte[] dst, int start, int length) {
        int half = (length + 1) / 2;
        byte last = in[0];
        dst[start] = last;
        for (int i = 1; i < length; i++) {
            int d = in[i] + last - 128;
            byte b = (byte) (d & 0xFF);
            last = b;
            if (i < half) {
                dst[start + i * 2] = b;
            } else {
                dst[start + (i - half) * 2 + 1] = b;
            }
        }
    }
}
