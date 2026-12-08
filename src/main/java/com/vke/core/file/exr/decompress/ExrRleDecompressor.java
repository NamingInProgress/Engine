package com.vke.core.file.exr.decompress;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;
import java.util.Arrays;

public class ExrRleDecompressor implements ExrDecompressor{
    @Override
    public void decompress(InputStream stream, byte[] dst, int start, int length, boolean disableChecksums) throws IOException {
        byte[] tmp = new byte[length];
        int byteCount = 0;
        int r;
        while (byteCount < length) {
            r = stream.read();
            if (r == -1) {
                System.out.println("A");
                throw new EOFException();
            }
            byte control = (byte) r;
            int count;
            if (control < 0) {
                count = -control;
                count = Math.min(count, length - byteCount);
                r = stream.readNBytes(tmp, byteCount, count);
                if (r < count) {
                    System.out.println("B");
                    throw new EOFException();
                }
            } else {
                count = control + 1;
                count = Math.min(count, length - byteCount);
                r = stream.read();
                if (r == -1) {
                    System.out.println("C");
                    throw new EOFException();
                }
                byte toCopy = (byte) r;
                Arrays.fill(tmp, byteCount, byteCount + count, toCopy);
            }
            byteCount += count;
        }
        predictAndReorderDefault(tmp, dst, start, length);
    }
}
