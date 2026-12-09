package com.vke.api.file;

import com.vke.core.file.decoders.*;
import com.vke.core.file.wav.WAVDecoder;

import java.util.HashMap;
import java.util.function.Supplier;

public class Decoders {
    private static final Decoders INSTANCE = new Decoders();

    private final HashMap<String, Supplier<AnyDecoder>> decoders;

    private Decoders() {
        decoders = new HashMap<>();

        decoders.put(GzipDecoder.KEY, GzipDecoder::new);
        decoders.put(ZlibDecoder.KEY, ZlibDecoder::new);
        decoders.put(WAVDecoder.KEY, WAVDecoder::new);
        decoders.put(PngBmpDecoder.KEY, PngBmpDecoder::new);
        decoders.put(ObjDecoder.KEY, ObjDecoder::new);
        decoders.put(ExrBmpDecoder.KEY, ExrBmpDecoder::new);
        decoders.put(XmlDecoder.KEY, XmlDecoder::new);
        decoders.put(VkzImmDecoder.KEY, VkzImmDecoder::new);
        decoders.put(HdrBmpDecoder.KEY, HdrBmpDecoder::new);
        decoders.put(OggDecoderDecoder.KEY, OggDecoderDecoder::new);
    }

    public void register(String key, Supplier<AnyDecoder> newDecoder) {
        decoders.put(key, newDecoder);
    }

    @SuppressWarnings("unchecked")
    public static <D extends AnyDecoder> D make(String type) {
        try {
            return (D) INSTANCE.decoders.get(type).get();
        } catch (ClassCastException ignore) {
            return null;
        }
    }
}

