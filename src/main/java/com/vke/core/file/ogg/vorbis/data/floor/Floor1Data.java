package com.vke.core.file.ogg.vorbis.data.floor;

import com.vke.core.file.ogg.vorbis.Helpers;
import com.vke.core.file.ogg.vorbis.data.window.WindowData;

import java.io.IOException;
import java.util.Arrays;

public class Floor1Data {
    public static final int[] RANGE_VALS = {256, 128, 86, 64};

    public final boolean unused;
    private int[] xList, finalY;
    private boolean[] step2Flag;
    private int multiplier, floorValues;

    public Floor1Data(boolean unused) {
        this.unused = unused;
    }

    public Floor1Data(boolean unused, int[] xList, int[] finalY, boolean[] step2Flag, int multiplier, int floorValues) {
        this.unused = unused;
        this.xList = xList;
        this.finalY = finalY;
        this.step2Flag = step2Flag;
        this.multiplier = multiplier;
        this.floorValues = floorValues;

        if (!unused) {
            sortArrays();
        }
    }

    public void computeAndMultiply(WindowData windowData, float[] dst, float[] buffer) throws IOException {
        int n = windowData.n / 2;
        if (unused) {
            return;
        }

        Arrays.fill(buffer, 0, n, 0);

        int hx = 0;
        int hy = 0;
        int lx = 0;
        int ly = finalY[0] * multiplier;
        for (int i = 1; i < floorValues; i++) {
            if (step2Flag[i]) {
                hy = finalY[i] * multiplier;
                hx = xList[i];
                Helpers.render_line(lx, ly, hx, hy, buffer);
                lx = hx;
                ly = hy;
            }
        }

        Helpers.render_line(lx, ly, n, ly, buffer);

        for (int i = 0; i < n; i++) {
            dst[i] *= Floor1InverseDbTable.VALUES[(int) buffer[i]];
        }
    }

    private void sortArrays() {
        quicksortStep(0, xList.length);
    }

    //ascending order
    private void quicksortStep(int start, int end) {
        if (end - start <= 1)
            return;

        int pivot = xList[start + (end - start) / 2];

        int i = start;
        int j = end - 1;

        while (i <= j) {
            while (xList[i] < pivot) i++;
            while (xList[j] > pivot) j--;

            if (i <= j) {
                swap(i, j);
                i++;
                j--;
            }
        }

        quicksortStep(start, j + 1);
        quicksortStep(i, end);
    }

    private void swap(int a, int b) {
        if (a == b) return;

        int t1 = xList[a];
        xList[a] = xList[b];
        xList[b] = t1;

        t1 = finalY[a];
        finalY[a] = finalY[b];
        finalY[b] = t1;

        boolean t2 = step2Flag[a];
        step2Flag[a] = step2Flag[b];
        step2Flag[b] = t2;
    }
}
