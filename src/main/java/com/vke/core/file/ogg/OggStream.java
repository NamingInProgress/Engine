package com.vke.core.file.ogg;

import com.vke.core.FileIdentifier;
import com.vke.core.audio.clip.AudioClip;
import com.vke.core.audio.pcm.reader.PCMReader;
import com.vke.core.audio.source.VorbisPCMReader;
import com.vke.core.file.ogg.vorbis.VorbisDecoder;
import com.vke.utils.io.SeekableInputStream;

import java.io.IOException;

public class OggStream implements AudioClip {
    private final FileIdentifier fid;

    public OggStream(FileIdentifier fid) {
        this.fid = fid;
    }

    @Override
    public PCMReader createReader() throws IOException {
        SeekableInputStream stream = fid.openSeekableInputStream();
        VorbisDecoder decoder = new VorbisDecoder(stream);
        return new VorbisPCMReader(decoder);
    }
}
