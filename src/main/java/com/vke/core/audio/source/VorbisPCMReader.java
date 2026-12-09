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

    private float[][] pending;
    private int pendingPos;
    private boolean failed;

    public VorbisPCMReader(VorbisDecoder decoder) throws IOException {
        this.decoder = decoder;
        this.info = decoder.decodeMeta();
        this.resampler = new StreamingResampler(PlaybackState.SAMPLE_RATE);
    }

    @Override
    public int fetchFrames(float[][] dst, int dstPos, int frames) {
        int written = 0;
        int maxFrames = Math.min(frames, dst.length - dstPos);
        while (written < maxFrames) {
            if (pending == null || pendingPos >= pending.length) {
                if (failed) break;
                try {
                    float[][] decoded = decoder.decodeAudioPacket();
                    if (decoded == null || decoded.length == 0 || decoded[0] == null || decoded[0].length == 0) break;
                    int channels = decoded.length;
                    int srcFrames = decoded[0].length;
                    float[][] frameMajor = new float[srcFrames][channels];
                    for (int f = 0; f < srcFrames; f++) for (int c = 0; c < channels; c++) frameMajor[f][c] = decoded[c][f];
                    int outFrames = info.sampleRate == PlaybackState.SAMPLE_RATE ? srcFrames : (int) Math.round(srcFrames * ((double) PlaybackState.SAMPLE_RATE / info.sampleRate));
                    pending = new float[outFrames][channels];
                    pendingPos = 0;
                    if (info.sampleRate == PlaybackState.SAMPLE_RATE) System.arraycopy(frameMajor, 0, pending, 0, srcFrames);
                    else {
                        int produced = resampler.resample(pending, frameMajor, 0, srcFrames, info.sampleRate, channels);
                        if (produced < pending.length) pending = java.util.Arrays.copyOf(pending, produced);
                    }
                } catch (IOException e) {
                    failed = true;
                    break;
                }
            }
            if (pendingPos >= pending.length) break;
            int count = Math.min(maxFrames - written, pending.length - pendingPos);
            System.arraycopy(pending, pendingPos, dst, dstPos + written, count);
            pendingPos += count;
            written += count;
        }
        position += written;
        return written;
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