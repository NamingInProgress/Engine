package com.vke.core.audio.clip;

import com.vke.core.audio.pcm.reader.PCMReader;

public interface AudioClip {
    PCMReader createReader();
}
