package com.vke.core.audio.pcm;

import java.util.Arrays;

/**
 * Linear resampler for streamed pcm in [frame][channel] layout.
 * <p>
 * The state (read position and the last frame of the previous chunk) is carried over between calls, so the
 * output is identical no matter how the input is split into chunks. A stateless version restarts the interpolation
 * at every chunk border, which is audible as a buzz when chunks are small (vorbis short blocks are only 64 frames).
 */
public final class StreamingResampler {
    //source frames consumed per output frame
    private final double step;

    //last frame of the previous chunk, sits at source index -1 relative to the next chunk
    private float[] previousFrame;

    //position of the next output frame in source coordinates, relative to the start of the next chunk
    private double position;

    public StreamingResampler(int sourceRate, int targetRate) {
        this.step = (double) sourceRate / targetRate;
    }

    /**
     * Resamples one chunk. Frames that need data from the next chunk are held back until it arrives.
     *
     * @return the resampled frames of this chunk, may be empty
     */
    public float[][] resample(float[][] chunk) {
        int length = chunk.length;
        if (length == 0) {
            return new float[0][];
        }

        int channels = chunk[0].length;
        int maxOut = (int) Math.ceil((length - position) / step) + 1;
        float[][] out = new float[Math.max(maxOut, 0)][];
        int produced = 0;

        //an output frame can be produced while both neighbours (low, low + 1) are available in this chunk
        while (Math.floor(position) + 1 <= length - 1) {
            int low = (int) Math.floor(position);
            float t = (float) (position - low);

            float[] lowFrame = low >= 0 ? chunk[low] : previousFrame;
            float[] highFrame = chunk[low + 1];

            float[] frame = new float[channels];
            for (int c = 0; c < channels; c++) {
                float a = lowFrame[c];
                frame[c] = a + t * (highFrame[c] - a);
            }
            out[produced++] = frame;
            position += step;
        }

        position -= length;
        previousFrame = chunk[length - 1];

        return produced == out.length ? out : Arrays.copyOf(out, produced);
    }
}
