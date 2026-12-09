package com.vke.core.file.ogg.vorbis.data;

import com.vke.utils.IntUtils;

public class IMDCT {
    public static class TwiddleFactors {
        private final float[] A, B, C;

        public TwiddleFactors(int n) {
            A = new float[n];
            B = new float[n];
            C = new float[n];

            for (int k = 0; k < n / 2; k++) {
                A[2 * k] = (float) Math.cos((4 * k * Math.PI) / n);
                A[2 * k + 1] = (float) -Math.sin((4 * k * Math.PI) / n);
                B[2 * k] = (float) Math.cos((2 * k + 1) * Math.PI / (2 * n));
                B[2 * k + 1] = (float) Math.sin((2 * k + 1) * Math.PI / (2 * n));
            }

            for (int k = 0; k < n / 8; k++) {
                C[2 * k] = (float) Math.cos(2 * (2 * k + 1) * Math.PI / n);
                C[2 * k + 1] = (float) -Math.sin(2 * (2 * k + 1) * Math.PI / n);
            }
        }
    }

    public static float[] referenceIMDCT(float[] spectrum, int n) {
        float[] output = new float[n];
        for (int p = 0; p < n; p++) {
            double sum = 0;
            for (int m = 0; m < n / 2; m++) sum += spectrum[m] * Math.cos(Math.PI / (2.0 * n) * (2 * p + 1 + n / 2.0) * (2 * m + 1));
            output[p] = (float) (sum * n / 4.0);
        }
        return output;
    }

    //based on here: https://media.taricorp.net/eusipco_corrected.pdf
    public static float[] compute(float[] spectrum, int n, TwiddleFactors tf) {
        int n2 = n / 2;
        int n4 = n / 4;
        int n8 = n / 8;
        int n34 = 3 * n / 4;
        int log2n = Integer.numberOfTrailingZeros(n);

        //pre-step.
        float[] u = new float[n];
        for (int k = 0; k < n2; k++) {
            u[k] = spectrum[k];
            u[k + n2] = -spectrum[n2 - k - 1];
        }

        //STEP 1
        float[] v = u.clone();

        for (int k = 0; k < n4; k++) {
            float facLeft = u[4 * k] - u[n - 4 * k - 1];
            float facRight = u[4 * k + 2] - u[n - 4 * k - 3];
            v[n - 4 * k - 1] = facLeft * tf.A[2 * k] - facRight * tf.A[2 * k + 1];
            v[n - 4 * k - 3] = facLeft * tf.A[2 * k + 1] + facRight * tf.A[2 * k];
        }

        //STEP 2
        float[] w = v.clone();

        for (int k = 0; k < n8; k++) {
            int p = n2 + 4 * k;
            float d1 = v[p + 3] - v[4 * k + 3];
            float d2 = v[p + 1] - v[4 * k + 1];
            w[p + 3] = v[p + 3] + v[4 * k + 3];
            w[p + 1] = v[p + 1] + v[4 * k + 1];
            w[4 * k + 3] = d1 * tf.A[n2 - 4 - 4 * k] - d2 * tf.A[n2 - 3 - 4 * k];
            w[4 * k + 1] = d2 * tf.A[n2 - 4 - 4 * k] + d1 * tf.A[n2 - 3 - 4 * k];
        }

        //STEP 3
        for (int l = 0; l <= log2n - 4; l++) {
            int k0 = (n >> (l + 2));
            int k1 = 1 << (l + 3);
            float[] next = new float[n];

            for (int r = 0; r < (n >> (l + 4)); r++) {
                for (int s = 0; s < (1 << (l + 1)); s++) {
                    int i0 = n - 1 - k0 * 2 * s - 4 * r;
                    int i1 = n - 1 - k0 * (2 * s + 1) - 4 * r;
                    int i2 = n - 3 - k0 * 2 * s - 4 * r;
                    int i3 = n - 3 - k0 * (2 * s + 1) - 4 * r;

                    float d1 = w[i0] - w[i1];
                    float d2 = w[i2] - w[i3];

                    next[i0] = w[i0] + w[i1];
                    next[i2] = w[i2] + w[i3];
                    next[i1] = d1 * tf.A[r * k1] - d2 * tf.A[r * k1 + 1];
                    next[i3] = d2 * tf.A[r * k1] + d1 * tf.A[r * k1 + 1];
                }
            }

            w = next;
        }

        //STEP 4
        int bits = log2n - 3;

        for (int i = 1; i < n8 - 1; i++) {
            int j = Integer.reverse(i) >>> (32 - bits);

            if (i < j) {
                for (int k = 1; k < 8; k += 2) {
                    float temp = w[8 * i + k];
                    w[8 * i + k] = w[8 * j + k];
                    w[8 * j + k] = temp;
                }
            }
        }

        //STEP 5
        float[] wHat = new float[n2];

        for (int k = 0; k < n2; k++) {
            wHat[k] = w[2 * k + 1];
        }

        //STEP 6
        float[] uTilde = new float[n];

        for (int k = 0; k < n8; k++) {
            uTilde[n - 1 - 2 * k] = wHat[4 * k];
            uTilde[n - 2 - 2 * k] = wHat[4 * k + 1];
            uTilde[n34 - 1 - 2 * k] = wHat[4 * k + 2];
            uTilde[n34 - 2 - 2 * k] = wHat[4 * k + 3];
        }

        //STEP 7
        float[] vTilde = new float[n];

        for (int k = 0; k < n8; k++) {
            int a = n2 + 2 * k;
            int b = n - 2 - 2 * k;
            int c = n2 + 1 + 2 * k;
            int d = n - 1 - 2 * k;

            float sum = uTilde[a] + uTilde[b];
            float diff = uTilde[a] - uTilde[b];
            float sum2 = uTilde[a + 1] + uTilde[b + 1];

            float cEven = tf.C[2 * k];
            float cOdd = tf.C[2 * k + 1];

            vTilde[a] = (sum + cOdd * diff + cEven * sum2) * 0.5f;
            vTilde[b] = (sum - cOdd * diff - cEven * sum2) * 0.5f;

            float sum3 = uTilde[c] + uTilde[d];
            float diff3 = uTilde[c] - uTilde[d];

            vTilde[c] = (diff3 + cOdd * sum3 - cEven * diff) * 0.5f;
            vTilde[d] = (-diff3 + cOdd * sum3 - cEven * diff) * 0.5f;
        }

        //STEP 8
        float[] x = new float[n2];

        for (int k = 0; k < n4; k++) {
            float even = vTilde[n2 + 2 * k];
            float odd = vTilde[n2 + 2 * k + 1];

            x[k] = even * tf.B[2 * k] + odd * tf.B[2 * k + 1];
            x[n2 - 1 - k] = even * tf.B[2 * k + 1] - odd * tf.B[2 * k];
        }

        //post-step
        float[] result = new float[n];

        for (int k = 0; k < n4; k++) {
            result[k] = n4 * x[k + n4];
        }

        for (int k = n4; k < n34; k++) {
            result[k] = -n4 * x[n34 - k - 1];
        }

        for (int k = n34; k < n; k++) {
            result[k] = -n4 * x[k - n34];
        }

        return result;
    }
}