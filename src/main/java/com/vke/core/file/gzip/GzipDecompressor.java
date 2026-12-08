package com.vke.core.file.gzip;

import com.vke.core.file.deflate.decompress.BitUtils;
import com.vke.core.file.deflate.decompress.InflatingDevice;
import com.vke.core.file.deflate.decompress.check.Crc32;
import com.vke.core.file.deflate.exc.InflatingException;
import com.vke.core.file.io.bit.input.BitInputStream;
import com.vke.core.file.io.bit.BitOrdering;
import com.vke.core.file.io.bit.BitStreamUtils;
import com.vke.core.file.utils.WrappingDecompressor;

import java.io.IOException;

public class GzipDecompressor extends WrappingDecompressor {
    private static final int FTEXT    = 0x01;
    private static final int FHCRC    = 0x02;
    private static final int FEXTRA   = 0x04;
    private static final int FNAME    = 0x08;
    private static final int FCOMMENT = 0x10;

    private final BitInputStream stream;
    private InflatingDevice device;

    private CompressionMethod compressionMethod;
    private int flags;
    private int lastModified;
    private int os;

    private final Crc32 crc32;

    public GzipDecompressor(BitInputStream stream, boolean disableChecksums) {
        this.stream = stream;
        if (disableChecksums) {
            this.crc32 = null;
        } else {
            this.crc32 = new Crc32();
        }
    }

    @Override
    public void parseHeader() throws IOException {
        stream.setOrdering(BitOrdering.LSB_FIRST);
        int id1 = stream.readBits(8);
        int id2 = stream.readBits(8);

        if (id1 != 0x1f || id2 != 0x8b) {
            throw new IOException("Corrupted Gzip file.");
        }

        int cm = stream.readBits(8);
        if (cm < 0 || cm > 8) {
            throw new IOException("Illegal compression method used (" + cm + "). Expected value between 0 and =8");
        }
        compressionMethod = CompressionMethod.values()[cm];

        flags = stream.readBits(8);

        lastModified = stream.readBits(32);
        int compressorFlags = stream.readBits(8);
        os = stream.readBits(8);

        if (BitUtils.bitsContains(flags, FEXTRA)) {
            int xlen = BitStreamUtils.readLittleEndian16(stream);
            for (int i = 0; i < xlen; i++) {
                stream.readBits(8);
            }
        }

        if (BitUtils.bitsContains(flags, FNAME)) {
            String name = BitStreamUtils.readNullTermStr(stream, -1);
        }

        if (BitUtils.bitsContains(flags, FCOMMENT)) {
            String comment = BitStreamUtils.readNullTermStr(stream, -1);
        }

        if (BitUtils.bitsContains(flags, FHCRC)) {
            stream.readBits(8);
            stream.readBits(8);
        }

        this.device = new InflatingDevice(crc32, stream);
    }

    @Override
    public void parseFooter() throws IOException {
        stream.setOrdering(BitOrdering.LSB_FIRST);
        long crc32 = BitStreamUtils.readLittleEndian32(stream) & 0xffffffffL;
        long isize = BitStreamUtils.readLittleEndian32(stream) & 0xffffffffL;

        if (this.crc32 != null) {
            int deflateCrc32 = this.crc32.get();
            long computedCrc32 = deflateCrc32 & 0xffffffffL;

            if (computedCrc32 != crc32) {
                throw new IOException(String.format("CRC32 mismatch: expected=%08x actual=%08x", crc32, computedCrc32));
            }
        }
    }

    @Override
    protected boolean isFinished() {
        return device != null && device.isFinished();
    }

    @Override
    public int decompressBytes(byte[] dst, int start, int length) throws IOException {
        if (compressionMethod != CompressionMethod.DEFLATE) {
            throw new IOException("Illegal compression method used! Only Deflate can be used with gzip!");
        }
        if (device.isFinished()) {
            return -1;
        }
        try {
            return device.inflate(dst, start, length);
        } catch (InflatingException e) {
            throw new IOException(e);
        }
    }

    private enum CompressionMethod {
        RESERVED0,
        RESERVED1,
        RESERVED2,
        RESERVED3,
        RESERVED4,
        RESERVED5,
        RESERVED6,
        RESERVED7,
        DEFLATE
    }
}
