package com.vke.core.audio.pcm;

public final class StreamingResampler {
    private final int targetRate;

    public StreamingResampler(int targetRate) {
        this.targetRate = targetRate;
    }

    public int resample(float[][] out, float[][] pcm, int offset, int length, int sourceRate, int channels) {
        if (sourceRate == targetRate) {
            System.arraycopy(pcm, offset, out, 0, length);
            return length;
        }

        double ratio = (double) targetRate / sourceRate;
        double invRatio = (double) sourceRate / targetRate;
        int outFrames = (int) Math.round(length * ratio);
        int maxFrame = offset + length - 1;

        for (int e = 0; e < outFrames; e++) {
            double srcPos = offset + e * invRatio;
            int lowFrame = (int) srcPos;
            int highFrame = lowFrame + 1;
            if (highFrame > maxFrame) {
                highFrame = maxFrame;
            }
            float t = (float) (srcPos - lowFrame);

            float[] lowRow = pcm[lowFrame];
            float[] highRow = pcm[highFrame];
            float[] outRow = out[e];

            for (int c = 0; c < channels; c++) {
                float a = lowRow[c];
                outRow[c] = a + t * (highRow[c] - a);
            }
        }

        return outFrames;
    }
}