package com.vke.core.assets2.convert.builtin;

import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverters;

public class __BuiltinConverters {
    public static void register(AssetContext context) {
        AssetConverters converters = context.getConverters();
        converters.register(new X2X());
        converters.register(new Xml2Material());
        converters.register(new Vkz2Font());
        converters.register(new Obj2Meshprefab());
        converters.register(new Bitmap2Texture());
        converters.register(new Xml2Pipeline());
        converters.register(new Wav2AudioPre());
        converters.register(new Fid2OggStream());
    }
}
