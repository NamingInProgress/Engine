package com.vke.core.audio.source;

import com.vke.core.audio.pcm.PCMInfo;
import com.vke.core.audio.pcm.StreamingResampler;
import com.vke.core.audio.pcm.reader.PCMReader;
import com.vke.core.audio.playback.PlaybackState;
import com.vke.core.file.ogg.vorbis.VorbisDecoder;

import java.io.IOException;

public class VorbisPCMReader implements PCMReader {
    private long position;
    private final VorbisDecoder decoder;
    private final StreamingResampler resampler;
    private final PCMInfo info;

    private float[][] resampleBuf;

    public VorbisPCMReader(VorbisDecoder decoder) throws IOException {
        this.decoder = decoder;
        this.info = decoder.decodeMeta();
        this.resampler = new StreamingResampler(PlaybackState.SAMPLE_RATE);
    }

    @Override
    public int fetchFrames(float[][] dst, int dstPos, int frames) {
        try {
            float[][] chSamples = decoder.decodeAudioPacket();
            if (chSamples == null || chSamples.length == 0 || chSamples[0] == null) {
                return 0;
            }

            int channels = chSamples.length;
            int srcFrames = chSamples[0].length;
            if (srcFrames == 0) {
                return 0;
            }

            float[][] frameMajor = new float[srcFrames][channels];
            for (int f = 0; f < srcFrames; f++) {
                for (int c = 0; c < channels; c++) {
                    frameMajor[f][c] = chSamples[c][f];
                }
            }

            int maxOut = Math.min(frames, dst.length - dstPos);
            if (maxOut <= 0) {
                return 0;
            }

            int expectedOut;
            if (info.sampleRate == PlaybackState.SAMPLE_RATE) {
                expectedOut = srcFrames;
            } else {
                expectedOut = (int) Math.round(srcFrames * ((double) PlaybackState.SAMPLE_RATE / info.sampleRate));
            }

            if (resampleBuf == null || resampleBuf.length < expectedOut) {
                resampleBuf = new float[expectedOut][channels];
            }

            int produced = resampler.resample(resampleBuf, frameMajor, 0, srcFrames, info.sampleRate, channels);
            int toCopy = Math.min(produced, maxOut);
            System.arraycopy(resampleBuf, 0, dst, dstPos, toCopy);

            position += toCopy;
            return toCopy;
        } catch (IOException e) {
            return 0;
        }
    }

    @Override
    public void seek(long frame) {
        this.position = frame;
    }

    @Override
    public long position() {
        return position;
    }

    @Override
    public PCMInfo getInfo() {
        return info;
    }
}