package com.vke.core.assets2.convert.builtin;

import com.vke.api.assets.Protocols;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.audio.ReadingPCMAudioClip;
import com.vke.core.audio.pcm.reader.PCMReader;
import com.vke.core.audio.source.VorbisPCMReader;
import com.vke.core.audio.source.WavPCMPreloadedReader;
import com.vke.core.file.ogg.vorbis.VorbisDecoder;

import java.io.IOException;

public class Ogg2Audio implements AssetConverter {
    @Override
    public String from() {
        return Protocols.OGG;
    }

    @Override
    public String to() {
        return Protocols.AUDIO_STREAMING;
    }

    @Override
    public ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException {
        VorbisDecoder ogg = data.getDataAs();
        PCMReader reader = new VorbisPCMReader(ogg);
        return new ResolvedAssetData(to(), new ReadingPCMAudioClip(reader), data.getAssetMeta());
    }
}
