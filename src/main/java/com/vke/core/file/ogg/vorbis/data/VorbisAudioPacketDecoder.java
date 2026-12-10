package com.vke.core.file.ogg.vorbis.data;

import com.vke.core.file.io.bit.input.BitInputStream;
import com.vke.core.file.ogg.vorbis.Helpers;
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

public class VorbisAudioPacketDecoder {
    private final VorbisPCMInfoExtension info;
    private final SetupHeader setup;
    private final IdentHeader ident;

    private BitInputStream bitStream;
    private float[][] prevBlock;
    private int prevN;

    public VorbisAudioPacketDecoder(VorbisPCMInfoExtension info) {
        this.info = info;
        this.setup = info.setupHeader();
        this.ident = info.identHeader();
    }

    public float[][] decodeAudioPacket(BitInputStream bitStream) throws IOException {
        this.bitStream = bitStream;

        int modeCount = setup.modes.length;
        int modeNumber = bitStream.readBits(Helpers.ilog(modeCount - 1));
        Mode mode = setup.modes[modeNumber];

        WindowDecoder windowDecoder = new WindowDecoder(info, mode, bitStream);
        WindowData windowData = windowDecoder.decodeWindow();

        int n = windowData.n;
        int n2 = n / 2;

        FloorCurveDecoder floorCurve = new FloorCurveDecoder(info, bitStream, mode);
        FloorCurveData[] curveDatas = floorCurve.decodeCurves();
        float[][] floorCurves = new float[ident.channels][];
        boolean[] floorUnused = new boolean[ident.channels];
        for (int i = 0; i < curveDatas.length; i++) {
            FloorCurveData data = curveDatas[i];
            float[] output = null;
            if (data.floor0Data != null) {
                output = data.floor0Data.compute(windowData);
                floorUnused[i] = data.floor0Data.unused;
            } else if (data.floor1Data != null) {
                output = data.floor1Data.compute(windowData);
                floorUnused[i] = data.floor1Data.unused;
            }

            if (output != null) {
                floorCurves[i] = output;
            }
        }

        // 4.3.3 in docs
        Mapping mapping = setup.mappings[mode.mapping()];
        for (int coupling_step = 0; coupling_step < mapping.couplingSteps(); coupling_step++) {
            int mag = mapping.magnitude()[coupling_step];
            int ang = mapping.angle()[coupling_step];
            if (!floorUnused[mag] || !floorUnused[ang]) {
                floorUnused[mag] = false;
                floorUnused[ang] = false;
            }
        }

        ResidueDecoder residueDecoder = new ResidueDecoder(info, mapping);
        float[][] residues = residueDecoder.decodeResidues(floorUnused, windowData, bitStream);

        //4.3.5 in docs -> inverse coupling
        for (int i = mapping.couplingSteps() - 1; i >= 0; i--) {
            float[] magnitudes = residues[mapping.magnitude()[i]];
            float[] angles = residues[mapping.angle()[i]];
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

        //spec says 64 bit integer is enough
        float[][] spectrum = new float[floorCurves.length][];
        for (int j = 0; j < floorCurves.length; j++) {
            float[] vec = new float[n2];
            if (floorUnused[j] || floorCurves[j] == null) {
                spectrum[j] = vec;
                continue;
            }
            for (int i = 0; i < vec.length; i++) {
                vec[i] = floorCurves[j][i] * residues[j][i];
            }
            spectrum[j] = vec;
        }


        float[] win = windowData.window;

        float[][] currentBlock = new float[ident.channels][n];
        IMDCT.TwiddleFactors factors = new IMDCT.TwiddleFactors(n);

        for (int ch = 0; ch < spectrum.length; ch++) {
            float[] y = IMDCT.compute(spectrum[ch], n, factors);
            for (int i = 0; i < n; i++) {
                currentBlock[ch][i] = y[i] * win[i];
            }
        }

        if (prevBlock == null) {
            prevBlock = currentBlock;
            prevN = n;
            return new float[0][ident.channels];
        }

        int outputFrames = (prevN + n) / 4;
        int prevStart = prevN / 2;
        int currStart = n / 2 - outputFrames;

        float[][] pcm = new float[outputFrames][ident.channels];

        for (int i = 0; i < outputFrames; i++) {
            int prevIndex = prevStart + i;
            int currIndex = currStart + i;
            boolean prevInRange = prevIndex >= 0 && prevIndex < prevN;
            boolean currInRange = currIndex >= 0 && currIndex < n;

            for (int ch = 0; ch < ident.channels; ch++) {
                float previous = prevInRange ? prevBlock[ch][prevIndex] : 0f;
                float current = currInRange ? currentBlock[ch][currIndex] : 0f;

                pcm[i][ch] = previous + current;
            }
        }

        prevBlock = currentBlock;
        prevN = n;

        return pcm;
    }

    public void reset() {
        prevBlock = null;
    }
}
