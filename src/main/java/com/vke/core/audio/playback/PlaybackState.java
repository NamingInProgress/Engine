package com.vke.core.audio.playback;

import com.vke.api.audio.playback.PlayingAudio;
import com.vke.core.audio.pcm.PCMInfo;
import com.vke.core.audio.pcm.reader.PCMReader;

import java.util.concurrent.ConcurrentLinkedQueue;

public class PlaybackState implements PlayingAudio {
    public static final int SAMPLE_RATE = 48000;
    public static final int BLOCK_SIZE = 1024;

    private float[][] block;
    private int blockPos;
    private int blockSize;
    private PCMReader reader;
    private PCMInfo info;

    private boolean stopped;
    private boolean eof;

    private float volume, pan;
    private boolean looping;

    private final ConcurrentLinkedQueue<Runnable> commands = new ConcurrentLinkedQueue<>();

    private PlaybackState() {}

    public static PlaybackState fromReader(PCMReader reader) {
        PCMInfo info = reader.getInfo();
        PlaybackState state = new PlaybackState();
        state.block = new float[BLOCK_SIZE][info.channels];
        state.blockPos = 0;
        state.reader = reader;
        state.info = info;
        state.volume = 1f;
        state.pan = 0f;
        state.looping = false;

        state.refillBlock();
        return state;
    }

    public void processCommands() {
        Runnable command;
        while ((command = commands.poll()) != null) command.run();
    }

    private void refillBlock() {
        blockPos = 0;
        blockSize = 0;
        if (eof || stopped) {
            return;
        }

        int emptyReads = 0;
        while (blockSize < BLOCK_SIZE) {
            int read = reader.fetchFrames(block, blockSize, BLOCK_SIZE - blockSize);
            if (read > 0) {
                blockSize += read;
                emptyReads = 0;
            } else {
                emptyReads++;
                if (emptyReads >= 8) {
                    eof = true;
                    break;
                }
            }
        }
    }

    public float[] nextFrame() {
        if (stopped) {
            return new float[info.channels];
        }

        if (blockPos >= blockSize && !eof) {
            refillBlock();
        }

        if (blockPos >= blockSize) {
            if (looping) {
                seekFrame0(0);
                if (blockPos < blockSize) {
                    return block[blockPos++];
                }
            }
            return new float[info.channels];
        }

        float[] frame = block[blockPos++];
        if (blockPos >= blockSize && eof && looping) {
            seekFrame0(0);
        }
        return frame;
    }

    public boolean hasMoreFrames() {
        if (stopped) return false;
        if (looping) return true;
        return !(eof && blockPos >= blockSize);
    }

    public PCMInfo getOriginalInfo() {
        return info;
    }

    @Override
    public void setLooping(boolean looping) {
        commands.add(() -> {
            this.looping = looping;
        });
    }

    @Override
    public void stop() {
        commands.add(() -> {
            stopped = true;
        });
    }

    public float getVolume() { return volume; }
    public float getPan() { return pan; }

    @Override
    public void setVolume(float volume) {
        commands.add(() -> {
            this.volume = volume;
        });
    }

    @Override
    public void setPan(float pan) {
        commands.add(() -> {
            this.pan = pan;
        });
    }

    @Override
    public void seek(long milliseconds) {
        long frame = (milliseconds * SAMPLE_RATE) / 1000L;
        seekFrame(frame);
    }

    @Override
    public void seekFrame(long frame) {
        commands.add(() -> {
            seekFrame0(frame);
        });
    }

    private void seekFrame0(long frame) {
        stopped = false;
        eof = false;
        reader.seek(Math.max(0L, frame));
        refillBlock();
    }
}