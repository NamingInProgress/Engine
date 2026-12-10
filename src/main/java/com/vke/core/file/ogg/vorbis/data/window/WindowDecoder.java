package com.vke.core.file.ogg.vorbis.data.window;

import com.vke.core.file.io.bit.input.BitInputStream;
import com.vke.core.file.ogg.vorbis.data.Fn;
import com.vke.core.file.ogg.vorbis.header.IdentHeader;
import com.vke.core.file.ogg.vorbis.header.VorbisPCMInfoExtension;
import com.vke.core.file.ogg.vorbis.header.setup.Mode;

import java.io.IOException;

public class WindowDecoder {
    //0 = !blockflag
    //1 = blockflag && !nextFlag && !prevFlag
    //2 = blockflag && !nextFlag && prevFlag
    //3 = blockflag && nextFlag && !prevFlag
    //4 = blockflag && nextFlag && prevFlag
    private final WindowData[] datas = new WindowData[5];

    public WindowDecoder(VorbisPCMInfoExtension info) {
        IdentHeader ident = info.identHeader();
        this.datas[0] = precomputeData(ident, false, false, false);
        this.datas[1] = precomputeData(ident, true, false, false);
        this.datas[2] = precomputeData(ident, true, false, true);
        this.datas[3] = precomputeData(ident, true, true, false);
        this.datas[4] = precomputeData(ident, true, true, true);
    }

    private WindowData precomputeData(IdentHeader ident, boolean blockFlag, boolean nextFlag, boolean prevFlag) {
        //so spec says window size can be at most 8192 or smth so int is fine
        int n;
        if (blockFlag) {
            n = (int) ident.blockSize1;
        } else {
            n = (int) ident.blockSize0;
        }

        int center = n / 2;
        long leftStart;
        long leftEnd;
        long leftN;
        if (blockFlag && !prevFlag) {
            long n4 = n / 4;
            long bs04 = ident.blockSize0 / 4;
            leftStart = n4 - bs04;
            leftEnd = n4 + bs04;
            leftN = ident.blockSize0 / 2;
        } else {
            leftStart = 0;
            leftEnd = center;
            leftN = center; // aka n/2
        }

        long rightStart;
        long rightEnd;
        long rightN;
        if (blockFlag && !nextFlag) {
            long n34 = n * 3L / 4;
            long bs04 = ident.blockSize0 / 4;
            rightStart = n34 - bs04;
            rightEnd = n34 + bs04;
            rightN = ident.blockSize0 / 2;
        } else {
            rightStart = center;
            rightEnd = n;
            rightN = center; //aka n/2
        }

        float[] window = new float[n];
        for (int i = (int) leftStart; i < leftEnd; i++) {
            window[i] = Fn.windowLeftSlope(i, leftStart, leftN);
        }
        for (int i = (int) leftEnd; i < rightStart; i++) {
            window[i] = 1.0f;
        }
        for (int i = (int) rightStart; i < rightEnd; i++) {
            window[i] = Fn.windowRightSlope(i, rightStart, rightN);
        }

        return new WindowData(window, n);
    }

    public WindowData findWindow(BitInputStream bitStream, Mode mode) throws IOException {
        boolean blockFlag = mode.blockFlag();
        //so spec says window size can be at most 8192 or smth so int is fine
        if (mode.blockFlag()) {
            int bits = bitStream.readBits(2);
            //prevFlag is bit 0 and nextFlag is bit 1
            //so both together are 3
            return datas[1 + bits];
        } else {
            return datas[0];
        }
    }
}
