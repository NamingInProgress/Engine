package com.vke.core.audio.clip;

import com.vke.core.audio.pcm.reader.PCMReader;
import com.vke.core.audio.pcm.reader.SharedPCMReader;

public class PreloadedAudioClip implements AudioClip {
    private final PCMReader pcm;

    public PreloadedAudioClip(PCMReader pcm) {
        this.pcm = pcm;
    }

    @Override
    public PCMReader createReader() {
        return new SharedPCMReader(pcm);
    }
}
