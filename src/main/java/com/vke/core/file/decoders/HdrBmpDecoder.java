package com.vke.core.file.decoders;

import com.vke.api.file.DecodeException;
import com.vke.api.file.Decoder;
import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.core.Context;
import com.vke.core.file.hdr.HdrScanlineReader;
import com.vke.core.file.hdr.header.HdrHeader;
import com.vke.core.image.Bitmap;
import com.vke.core.services2.Services;

import java.io.IOException;
import java.io.InputStream;

public class HdrBmpDecoder implements Decoder<Bitmap> {
    public static final String KEY = "hdr-bmp";

    @Override
    public Bitmap decode(Context context, InputStream input) throws DecodeException {
        try {
            HdrHeader header = new HdrHeader(input);
            Renderer renderer = context.service(Services.RENDERER);
            return HdrScanlineReader.readBitmap(header, input, renderer.renderSystem().flipImages());
        } catch (IOException e) {
            e.printStackTrace();
            throw new DecodeException();
        }
    }
}
