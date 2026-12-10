package com.vke.api.file;

import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.utils.io.SeekableInputStream;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;

public interface Decoder<F> extends AnyDecoder {
    default boolean needsSeekSupport() {
        return false;
    }

    default F decodeWithSeekableSource(Context context, SeekableInputStream stream) throws DecodeException {
        return decode(context, stream);
    }

    F decode(Context context, InputStream input) throws DecodeException;

    default F decode(Context context, String path) throws DecodeException {
        return decode(context, Decoder.class.getResourceAsStream(path));
    }

    default F decode(Context context, FileIdentifier identifier) throws DecodeException {
        try {
            if (needsSeekSupport()) {
                return decodeWithSeekableSource(context, identifier.openSeekableInputStream());
            }
            return decode(context, identifier.openInputStream());
        } catch (IOException e) {
            throw new DecodeException(e);
        }
    }

    default F decode(Context context, byte[] data) throws DecodeException {
        return decode(context, new ByteArrayInputStream(data));
    }
}
