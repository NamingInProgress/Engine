package com.vke.core.file.ogg.vorbis.data;

public class IMDCT {
    public static class TwiddleFactors {
        private final float[] A, B, C;

        public TwiddleFactors(int n) {
            A = new float[n];
            B = new float[n];
            C = new float[n];

            for (int k = 0; k < n / 4; k++) {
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

    //from here: https://media.taricorp.net/eusipco_corrected.pdf
    public static float[] compute(float[] spectrum, int n, TwiddleFactors tf) {
        float n4 = n / 4f;
        int n4i = n / 4;
        int n8i = n / 8;
        int _3n4i = (3 * n) / 4;
        
        assert spectrum.length == n / 2;
        float[] Y = new float[n / 2];

        //pre-step
        for (int k = 0; k < n / 2; k++) {
            Y[k] = spectrum[k];
        }
        for (int k = n / 2; k < n; k++) {
            Y[k] = -spectrum[n - k - 1];
        }

        //KERNEL
        //Step 1
        for (int k = 0; k < n4i; k++) {

        }

        //post-step
        for (int k = 0; k < n4i; k++) {
            Y[k] = n4 * Y[k + n4i];
        }
        for (int k = n4i; k < _3n4i; k++) {
            Y[k] = n4 * (-Y[_3n4i - k - 1]);
        }
        for (int k = _3n4i; k < n; k++) {
            Y[k] = n4 * (-Y[k - _3n4i]);
        }

        return Y;
    }
}
