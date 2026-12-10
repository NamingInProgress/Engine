package com.vke.core.file.decoders;

import com.vke.api.file.DecodeException;
import com.vke.api.file.Decoder;
import com.vke.core.Context;
import com.vke.core.file.ogg.vorbis.VorbisDecoder;
import com.vke.utils.io.SeekableInputStream;

import java.io.InputStream;

public class OggDecoderDecoder implements Decoder<VorbisDecoder> {
    public static final String KEY = "ogg";

    @Override
    public VorbisDecoder decode(Context context, InputStream input) throws DecodeException {
        throw new UnsupportedOperationException("I need a seekable input!");
    }

    @Override
    public boolean needsSeekSupport() {
        return true;
    }

    @Override
    public VorbisDecoder decodeWithSeekableSource(Context context, SeekableInputStream stream) throws DecodeException {
        return new VorbisDecoder(stream);
    }
}
