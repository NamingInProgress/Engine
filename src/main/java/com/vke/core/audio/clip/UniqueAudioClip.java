package com.vke.core.audio.clip;

import com.vke.core.audio.pcm.reader.PCMReader;

public class UniqueAudioClip implements AudioClip {
    private final PCMReader reader;

    public UniqueAudioClip(PCMReader reader) {
        this.reader = reader;
    }

    @Override
    public PCMReader createReader() {
        return reader;
    }
}
