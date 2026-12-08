package com.vke.api.file;

import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.VkeProperties;

import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.util.Arrays;

public interface ByteDecoder extends Decoder<byte[]> {
    default void setSource(byte[] src, boolean disableChecksums) {
        setSource(src, 0, src.length, disableChecksums);
    }

    default void setSource(byte[] src, int start, int length, boolean disableChecksums) {
        setSource(new ByteArrayInputStream(src, start, length), disableChecksums);
    }

    void setSource(InputStream stream, boolean disableChecksums);

    default int decode(byte[] dst) throws DecodeException {
        return decode(dst, 0, dst.length);
    }

    /// returns -1 when done
    int decode(byte[] dst, int start, int length) throws DecodeException;

    @Override
    default byte[] decode(Context context, InputStream input) throws DecodeException {
        boolean disableChecksums = VkeProperties.disableChecksums(context);
        setSource(input, disableChecksums);
        final int BUF_SIZE = 4096;
        int bytesRead = 0;
        byte[] buffer = new byte[BUF_SIZE];
        while (true) {
            int read = decode(buffer, bytesRead, BUF_SIZE);
            if (read == -1) {
                buffer = Arrays.copyOf(buffer, bytesRead);
                break;
            }
            bytesRead += read;
            buffer = Arrays.copyOf(buffer, buffer.length + BUF_SIZE);
        }

        return buffer;
    }
}
