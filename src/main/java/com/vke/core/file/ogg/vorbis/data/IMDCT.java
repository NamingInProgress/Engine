package com.vke.core.file.ogg.vorbis.data;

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

    //based on here: https://media.taricorp.net/eusipco_corrected.pdf
    public static void compute(float[] arr, float[] out, float[] window, int n, TwiddleFactors tf) {
        int n2 = n / 2;
        int n4 = n / 4;
        int n8 = n / 8;
        int n34 = 3 * n / 4;
        int log2n = Integer.numberOfTrailingZeros(n);

        //pre-step.
        for (int k = 0; k < n2; k++) {
            arr[k + n2] = -arr[n2 - k - 1];
        }

        //STEP 1

        for (int k = 0; k < n4; k++) {
            float facLeft = arr[4 * k] - arr[n - 4 * k - 1];
            float facRight = arr[4 * k + 2] - arr[n - 4 * k - 3];
            arr[n - 4 * k - 1] = facLeft * tf.A[2 * k] - facRight * tf.A[2 * k + 1];
            arr[n - 4 * k - 3] = facLeft * tf.A[2 * k + 1] + facRight * tf.A[2 * k];
        }

        //STEP 2

        for (int k = 0; k < n8; k++) {
            int p = n2 + 4 * k;
            float d1 = arr[p + 3] - arr[4 * k + 3];
            float d2 = arr[p + 1] - arr[4 * k + 1];
            arr[p + 3] = arr[p + 3] + arr[4 * k + 3];
            arr[p + 1] = arr[p + 1] + arr[4 * k + 1];
            arr[4 * k + 3] = d1 * tf.A[n2 - 4 - 4 * k] - d2 * tf.A[n2 - 3 - 4 * k];
            arr[4 * k + 1] = d2 * tf.A[n2 - 4 - 4 * k] + d1 * tf.A[n2 - 3 - 4 * k];
        }

        //STEP 3
        for (int l = 0; l <= log2n - 4; l++) {
            int k0 = (n >> (l + 2));
            int k1 = 1 << (l + 3);

            for (int r = 0; r < (n >> (l + 4)); r++) {
                for (int s = 0; s < (1 << (l + 1)); s++) {
                    int i0 = n - 1 - k0 * 2 * s - 4 * r;
                    int i1 = n - 1 - k0 * (2 * s + 1) - 4 * r;
                    int i2 = n - 3 - k0 * 2 * s - 4 * r;
                    int i3 = n - 3 - k0 * (2 * s + 1) - 4 * r;

                    float d1 = arr[i0] - arr[i1];
                    float d2 = arr[i2] - arr[i3];

                    arr[i0] = arr[i0] + arr[i1];
                    arr[i2] = arr[i2] + arr[i3];
                    arr[i1] = d1 * tf.A[r * k1] - d2 * tf.A[r * k1 + 1];
                    arr[i3] = d2 * tf.A[r * k1] + d1 * tf.A[r * k1 + 1];
                }
            }
        }

        //STEP 4
        int bits = log2n - 3;

        for (int i = 1; i < n8 - 1; i++) {
            int j = Integer.reverse(i) >>> (32 - bits);

            if (i < j) {
                for (int k = 1; k < 8; k += 2) {
                    float temp = arr[8 * i + k];
                    arr[8 * i + k] = arr[8 * j + k];
                    arr[8 * j + k] = temp;
                }
            }
        }

        //STEP 5

        for (int k = 0; k < n2; k++) {
            arr[k] = arr[2 * k + 1];
        }

        //STEP 6

        for (int k = 0; k < n8; k++) {
            arr[n - 1 - 2 * k] = arr[4 * k];
            arr[n - 2 - 2 * k] = arr[4 * k + 1];
            arr[n34 - 1 - 2 * k] = arr[4 * k + 2];
            arr[n34 - 2 - 2 * k] = arr[4 * k + 3];
        }

        //STEP 7

        for (int k = 0; k < n8; k++) {
            int a = n2 + 2 * k;
            int b = n - 2 - 2 * k;
            int c = n2 + 1 + 2 * k;
            int d = n - 1 - 2 * k;

            float sum = arr[a] + arr[b];
            float diff = arr[a] - arr[b];
            float sum2 = arr[a + 1] + arr[b + 1];

            float cEven = tf.C[2 * k];
            float cOdd = tf.C[2 * k + 1];

            arr[a] = (sum + cOdd * diff + cEven * sum2) * 0.5f;
            arr[b] = (sum - cOdd * diff - cEven * sum2) * 0.5f;

            float sum3 = arr[c] + arr[d];
            float diff3 = arr[c] - arr[d];

            arr[c] = (diff3 + cOdd * sum3 - cEven * diff) * 0.5f;
            arr[d] = (-diff3 + cOdd * sum3 - cEven * diff) * 0.5f;
        }

        //STEP 8

        for (int k = 0; k < n4; k++) {
            float even = arr[n2 + 2 * k];
            float odd = arr[n2 + 2 * k + 1];

            arr[k] = even * tf.B[2 * k] + odd * tf.B[2 * k + 1];
            arr[n2 - 1 - k] = even * tf.B[2 * k + 1] - odd * tf.B[2 * k];
        }


        //post-step
        for (int k = 0; k < n4; k++) {
            out[k] = 0.5f * arr[k + n4] * window[k];
        }

        for (int k = n4; k < n34; k++) {
            out[k] = -0.5f * arr[n34 - k - 1] * window[k];
        }

        for (int k = n34; k < n; k++) {
            out[k] = -0.5f * arr[k - n34] * window[k];
        }
    }
}