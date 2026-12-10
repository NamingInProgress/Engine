package com.vke.core.file.ogg.vorbis.data;

import com.vke.core.file.io.bit.input.BitInputStream;
import com.vke.core.file.ogg.vorbis.Helpers;
import com.vke.core.file.ogg.vorbis.VorbisStreamUndecodableException;
import com.vke.core.file.ogg.vorbis.data.floor.Floor0Data;
import com.vke.core.file.ogg.vorbis.data.floor.Floor1Data;
import com.vke.core.file.ogg.vorbis.data.floor.FloorCurveData;
import com.vke.core.file.ogg.vorbis.data.floor.FloorCurveDecoder;
import com.vke.core.file.ogg.vorbis.data.residue.ResidueDecoder;
import com.vke.core.file.ogg.vorbis.data.window.WindowData;
import com.vke.core.file.ogg.vorbis.data.window.WindowDecoder;
import com.vke.core.file.ogg.vorbis.header.IdentHeader;
import com.vke.core.file.ogg.vorbis.header.VorbisPCMInfoExtension;
import com.vke.core.file.ogg.vorbis.header.setup.Mapping;
import com.vke.core.file.ogg.vorbis.header.setup.Mode;
import com.vke.core.file.ogg.vorbis.header.setup.SetupHeader;

import java.io.IOException;
import java.util.Arrays;

public class VorbisAudioPacketDecoder {
    private final VorbisPCMInfoExtension info;
    private final SetupHeader setup;
    private final IdentHeader ident;

    private final WindowDecoder windowDecoder;
    private final FloorCurveDecoder floorCurveDecoder;
    private final ResidueDecoder residueDecoder;

    private float[][] prevBlock;
    private int prevN;

    private final IMDCT.TwiddleFactors[] twiddleFactors;

    private final float[][] scratchBuffer;
    private final float[] floorBuffer;
    private final float[] imdctBuffer;

    public VorbisAudioPacketDecoder(VorbisPCMInfoExtension info) {
        this.info = info;
        this.setup = info.setupHeader();
        this.ident = info.identHeader();

        this.windowDecoder = new WindowDecoder(info);
        this.floorCurveDecoder = new FloorCurveDecoder(info);
        this.residueDecoder = new ResidueDecoder(info);

        this.scratchBuffer = new float[ident.channels][(int) ident.blockSize1];
        this.floorBuffer = new float[(int) (ident.blockSize1 / 2)];
        this.imdctBuffer = new float[(int) (ident.blockSize1)];

        this.twiddleFactors = new IMDCT.TwiddleFactors[] {
                new IMDCT.TwiddleFactors((int) ident.blockSize0),
                new IMDCT.TwiddleFactors((int) ident.blockSize1)
        };
    }

    public float[][] decodeAudioPacket(BitInputStream bitStream) throws IOException {
        int modeCount = setup.modes.length;
        int modeNumber = bitStream.readBits(Helpers.ilog(modeCount - 1));
        Mode mode = setup.modes[modeNumber];
        Mapping mapping = setup.mappings[mode.mapping()];

        WindowData windowData = windowDecoder.findWindow(bitStream, mode);

        int n = windowData.n;
        int n2 = n / 2;
        int nch = ident.channels;

        FloorCurveData[] curveDatas = floorCurveDecoder.decodeCurves(mapping, bitStream);
        boolean[] floorUnused = new boolean[ident.channels];
        for (int j = 0; j < nch; j++) {
            FloorCurveData data = curveDatas[j];
            if (data.floor0Data != null) {
                floorUnused[j] = data.floor0Data.unused;
            } else if (data.floor1Data != null) {
                floorUnused[j] = data.floor1Data.unused;
            }
        }

        // 4.3.3 in docs
        for (int coupling_step = 0; coupling_step < mapping.couplingSteps(); coupling_step++) {
            int mag = mapping.magnitude()[coupling_step];
            int ang = mapping.angle()[coupling_step];
            if (!floorUnused[mag] || !floorUnused[ang]) {
                floorUnused[mag] = false;
                floorUnused[ang] = false;
            }
        }

        residueDecoder.decodeResidues(mapping, floorUnused, windowData, bitStream, scratchBuffer);

        //4.3.5 in docs -> inverse coupling
        for (int i = mapping.couplingSteps() - 1; i >= 0; i--) {
            float[] magnitudes = scratchBuffer[mapping.magnitude()[i]];
            float[] angles = scratchBuffer[mapping.angle()[i]];
            for (int mag = 0; mag < magnitudes.length; mag++) {
                float m = magnitudes[mag];
                float a = angles[mag];
                float newM, newA;
                if (m > 0) {
                    if (a > 0) {
                        newM = m;
                        newA = m - a;
                    } else {
                        newA = m;
                        newM = m + a;
                    }
                } else {
                    if (a > 0) {
                        newM = m;
                        newA = m + a;
                    } else {
                        newA = m;
                        newM = m - a;
                    }
                }
                magnitudes[mag] = newM;
                angles[mag] = newA;
            }
        }

        for (int j = 0; j < nch; j++) {
            FloorCurveData data = curveDatas[j];
            if (floorUnused[j] || data == null) {
                Arrays.fill(scratchBuffer[j], 0, n2, 0);
                continue;
            }

            if (data.floor0Data != null) {
                Floor0Data data0 = data.floor0Data;
                data0.computeAndMultiply(windowData, scratchBuffer[j]);
            } else if (data.floor1Data != null) {
                Floor1Data data1 = data.floor1Data;
                data1.computeAndMultiply(windowData, scratchBuffer[j], floorBuffer);
            } else {
                throw new VorbisStreamUndecodableException("it has to be either floor0 or floor1");
            }
        }

        float[] win = windowData.window;

        IMDCT.TwiddleFactors factors;
        if (n == ident.blockSize0) {
            factors = twiddleFactors[0];
        } else {
            factors = twiddleFactors[1];
        }

        int outputFrames = (prevN + n) / 4;
        int prevStart = prevN / 2;
        int currStart = n / 2 - outputFrames;

        float[][] pcm = null;

        boolean wasFirstBlock = false;
        for (int ch = 0; ch < nch; ch++) {
            if (prevBlock == null) {
                wasFirstBlock = true;
                prevBlock = new float[nch][(int) ident.blockSize1];
                prevN = n;
            }
            if (wasFirstBlock) {
                IMDCT.compute(scratchBuffer[ch], prevBlock[ch], win, n, factors);
            } else {
                IMDCT.compute(scratchBuffer[ch], imdctBuffer, win, n, factors);

                if (pcm == null) {
                    pcm = new float[outputFrames][nch];
                }

                for (int i = 0; i < outputFrames; i++) {
                    int prevIndex = prevStart + i;
                    int currIndex = currStart + i;
                    boolean prevInRange = prevIndex >= 0 && prevIndex < prevN;
                    boolean currInRange = currIndex >= 0 && currIndex < n;
                    float previous = prevInRange ? prevBlock[ch][prevIndex] : 0f;
                    float current = currInRange ? imdctBuffer[currIndex] : 0f;

                    pcm[i][ch] = previous + current;
                }

                System.arraycopy(imdctBuffer, 0, prevBlock[ch], 0, n);
            }
        }

        if (wasFirstBlock) {
            return new float[0][nch];
        }

        prevN = n;

        return pcm;
    }

    public void reset() {
        prevBlock = null;
    }
}
