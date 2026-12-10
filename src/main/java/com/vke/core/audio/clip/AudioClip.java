package com.vke.core.audio.clip;

import com.vke.core.audio.pcm.reader.PCMReader;

import java.io.IOException;

public interface AudioClip {
    PCMReader createReader() throws IOException;
}
