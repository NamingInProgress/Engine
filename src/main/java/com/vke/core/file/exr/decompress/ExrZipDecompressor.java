package com.vke.core.file.exr.decompress;

import com.vke.api.file.ByteDecoder;
import com.vke.api.file.DecodeException;
import com.vke.api.file.Decoders;
import jdk.incubator.vector.ByteVector;
import jdk.incubator.vector.IntVector;
import jdk.incubator.vector.VectorShape;
import jdk.incubator.vector.VectorSpecies;

import java.io.EOFException;
import java.io.IOException;
import java.io.InputStream;

public class ExrZipDecompressor implements ExrDecompressor {
    @Override
    public void decompress(InputStream stream, byte[] dst, int start, int length, boolean disableChecksums) throws IOException {
        try {
            ByteDecoder zlib = Decoders.make("zlib");
            if (zlib == null) throw new IOException("No zlib decoder found");
            zlib.setSource(stream, disableChecksums);

            byte[] tmp = new byte[length];
            for (int n = 0; n < length;) {
                int read = zlib.decode(tmp, n, length - n);
                if (read == -1) {
                    throw new EOFException(String.format("Inflating stopped too early! (%d out of %d read)", n + 1, length));
                }
                n += read;
            }
            predictAndReorderDefault(tmp, dst, start, length);
        } catch (DecodeException e) {
            throw new IOException(e);
        }
    }
}
