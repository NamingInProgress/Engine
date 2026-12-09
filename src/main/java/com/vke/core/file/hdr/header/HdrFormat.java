package com.vke.core.file.hdr.header;

import java.io.IOException;

public enum HdrFormat {
    RGBE,
    XYZE;

    public static HdrFormat ofString(String name) throws IOException {
        if ("32-bit_rle_rgbe".equals(name)) {
            return HdrFormat.RGBE;
        } else if ("32-bit_rle_xyze".equals(name)) {
            return HdrFormat.XYZE;
        } else {
            throw new IOException("Illegal hdr format: " + name);
        }
    }
}
