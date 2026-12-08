package com.vke.core.file.png.chunks;

import com.vke.core.file.utils.DataUtils;

import java.io.IOException;
import java.io.InputStream;

public class PLTE extends PngChunk {
    private int[][] palette;

    @Override
    protected void readContents(InputStream stream) throws IOException {
        if (dataLength % 3 != 0) {
            throw new IOException("Chunk data length is not divisible by 3!");
        }

        int entries = dataLength / 3;

        if (entries > 256) {
            throw new IOException("Palette cannot contain more than 256 entries");
        }

        palette = new int[entries][3];
        if (checksum != null) {
            byte[] bytes = new byte[entries * 3];
            for (int i = 0; i < entries; i++) {
                int r = DataUtils.readU8(stream);
                int g = DataUtils.readU8(stream);
                int b = DataUtils.readU8(stream);
                palette[i][0] = r;
                palette[i][1] = g;
                palette[i][2] = b;
                bytes[i * 3] = (byte) r;
                bytes[i * 3 + 1] = (byte) g;
                bytes[i * 3 + 2] = (byte) b;
            }
            checksum.update(bytes, 0, entries * 3);
        } else {
            for (int i = 0; i < entries; i++) {
                int r = DataUtils.readU8(stream);
                int g = DataUtils.readU8(stream);
                int b = DataUtils.readU8(stream);
                palette[i][0] = r;
                palette[i][1] = g;
                palette[i][2] = b;
            }
        }
    }

    public int[][] getPalette() {
        return palette;
    }
}
