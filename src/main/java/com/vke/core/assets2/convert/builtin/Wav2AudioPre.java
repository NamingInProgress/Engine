package com.vke.core.assets2.convert.builtin;

import com.vke.api.assets.Protocols;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.AssetData;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.audio.AudioException;
import com.vke.core.audio.PreloadedAudioClip;
import com.vke.core.audio.pcm.reader.PCMReader;
import com.vke.core.audio.source.WavPCMPreloadedReader;
import com.vke.core.file.wav.WAVFile;

import java.io.IOException;

public class Wav2AudioPre implements AssetConverter {
    @Override
    public String from() {
        return Protocols.WAV;
    }

    @Override
    public String to() {
        return Protocols.AUDIO_PRELOADED;
    }

    @Override
    public ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException {
        WAVFile wav = data.getDataAs();
        try {
            PCMReader reader = new WavPCMPreloadedReader(wav);
            return new ResolvedAssetData(to(), new PreloadedAudioClip(reader), data.getAssetMeta());
        } catch (AudioException e) {
            throw new IOException(e);
        }
    }
}
