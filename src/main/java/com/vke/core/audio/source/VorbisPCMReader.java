package com.vke.core.audio.source;

import com.vke.core.audio.pcm.PCMInfo;
import com.vke.core.audio.pcm.StreamingResampler;
import com.vke.core.audio.pcm.reader.PCMReader;
import com.vke.core.audio.playback.PlaybackState;
import com.vke.core.file.ogg.vorbis.VorbisDecoder;

import java.io.EOFException;
import java.io.IOException;

public class VorbisPCMReader implements PCMReader {
    private static final float[][] SILENCE = new float[0][];

    private final VorbisDecoder decoder;
    private final PCMInfo info;
    private final StreamingResampler resampler;

    private long position;

    private float[][] pending = SILENCE;
    private int pendingPos;
    private boolean finished;

    public VorbisPCMReader(VorbisDecoder decoder) throws IOException {
        this.decoder = decoder;
        this.info = decoder.decodeMeta();

        if (info.sampleRate == PlaybackState.SAMPLE_RATE) {
            this.resampler = null;
        } else {
            this.resampler = new StreamingResampler(info.sampleRate, PlaybackState.SAMPLE_RATE);
        }
    }

    @Override
    public int fetchFrames(float[][] dst, int dstPos, int frames) {
        int maxFrames = Math.min(frames, dst.length - dstPos);
        int written = 0;

        while (written < maxFrames && fillPending()) {
            int count = Math.min(maxFrames - written, pending.length - pendingPos);
            System.arraycopy(pending, pendingPos, dst, dstPos + written, count);
            pendingPos += count;
            written += count;
        }

        position += written;
        return written;
    }

    private boolean fillPending() {
        while (pendingPos >= pending.length) {
            if (finished) {
                return false;
            }

            float[][] decoded;
            try {
                decoded = decoder.decodeAudioPacket();
            } catch (IOException e) {
                finished = true;
                return false;
            }

            if (decoded == null) {
                finished = true;
                return false;
            }

            pending = resampler == null ? decoded : resampler.resample(decoded);
            pendingPos = 0;
        }
        return true;
    }

    @Override
    public void seek(long frame) {
        try {
            decoder.seek(frame);
            //todo maybe fix the resampler
            this.position = frame;
            pending = SILENCE;
            pendingPos = 0;
            finished = false;
        } catch (IOException e) {
            System.err.println("illegal seek to frame " + frame);
            e.printStackTrace();
        }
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
