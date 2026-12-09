package com.vke.core.file.png;

import com.vke.core.Context;
import com.vke.core.VkeProperties;
import com.vke.core.file.io.bit.input.FastBitInputStream;
import com.vke.core.file.io.bit.input.ShittyBitInputStream;
import com.vke.core.file.png.chunks.*;
import com.vke.core.file.zlib.ZlibDecompressor;
import com.vke.core.image.Bitmap;
import com.vke.utils.Stopwatch;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.SequenceInputStream;
import java.util.Vector;

public class PngFile {
    private static final byte[] SIGNATURE = {
            (byte) 137,
            (byte) 80,
            (byte) 78,
            (byte) 71,
            (byte) 13,
            (byte) 10,
            (byte) 26,
            (byte) 10
    };

    private final PngInfo pngInfo;
    private final Bitmap output;

    public PngFile(Context context, InputStream inputStream) throws IOException {
        this(context, inputStream, false);
    }

    public PngFile(Context context, InputStream inputStream, boolean flipVertically) throws IOException {
        if (!verifySignature(inputStream)) {
            throw new IOException("Illegal PNG file received!");
        }

        boolean disableChecksums = VkeProperties.disableChecksums(context);

        PngChunk first = PngChunk.readNextChunk(inputStream, disableChecksums);
        if (!(first instanceof IHDR ihdr)) {
            throw new IOException("Illegal chunk found! Expected IHDR!");
        }

        pngInfo = ihdr.getInfo();
        pngInfo.flipVertically = flipVertically;

        int[][] palette = null;

        Vector<InputStream> streams = new Vector<>();
        loop:
        while (true) {
            PngChunk chunk = PngChunk.readNextChunk(inputStream, disableChecksums);
            switch (chunk) {
                case IEND _:
                    break loop;
                case IDAT idat:
                    streams.add(new ByteArrayInputStream(idat.getZlibData()));
                    continue;
                case PLTE plte:
                    palette = plte.getPalette();
                    continue;
                default:
                    break;
            }
        }

        InputStream streamSequence = new SequenceInputStream(streams.elements());
        ZlibDecompressor idatDecompressor = new ZlibDecompressor(new FastBitInputStream(streamSequence), disableChecksums);

        if (pngInfo.interlacingMethod == PngInfo.InterlacingMethod.Adam7) {
            //then i hate my life
            output = Adam7ImageSampler.sample(pngInfo, idatDecompressor, palette);
        } else {
            output = SequentialImageSampler.sample(pngInfo, idatDecompressor, palette);
        }
    }

    public Bitmap getOutput() {
        return output;
    }

    public PngInfo getPngInfo() {
        return pngInfo;
    }

    private boolean verifySignature(InputStream stream) throws IOException {
        for (byte value : SIGNATURE) {
            int b = stream.read();
            if (b < 0) return false;
            if (((byte) b) != value) return false;
        }
        return true;
    }
}
