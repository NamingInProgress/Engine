package com.vke.core.file.ogg.vorbis.data;

import com.vke.core.file.io.bit.input.BitInputStream;
import com.vke.core.file.ogg.vorbis.Helpers;
import com.vke.core.file.ogg.vorbis.data.floor.FloorCurveData;
import com.vke.core.file.ogg.vorbis.data.floor.FloorCurveDecoder;
import com.vke.core.file.ogg.vorbis.data.residue.ResidueDecoder;
import com.vke.core.file.ogg.vorbis.data.window.WindowData;
import com.vke.core.file.ogg.vorbis.data.window.WindowDecoder;
import com.vke.core.file.ogg.vorbis.data.window.WindowPart;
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
    private WindowPart prevWindow;

    public VorbisAudioPacketDecoder(VorbisPCMInfoExtension info) {
        this.info = info;
        this.setup = info.setupHeader();
        this.ident = info.identHeader();
    }

    public Object decodeAudioPacket(BitInputStream bitStream) throws IOException {
        this.bitStream = bitStream;

        int modeCount = setup.modes.length;
        int modeNumber = bitStream.readBits(Helpers.ilog(modeCount - 1));
        Mode mode = setup.modes[modeNumber];

        WindowDecoder windowDecoder = new WindowDecoder(info, mode, bitStream);
        WindowData windowData = windowDecoder.decodeWindow();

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
            for (int n = 0; n < magnitudes.length; n++) {
                float m = magnitudes[n];
                float a = angles[n];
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
                magnitudes[n] = newM;
                angles[n] = newA;
            }
        }

        //spec says 64 bit integer is enough
        float[][] spectrum = new float[floorCurves.length][];
        for (int j = 0; j < floorCurves.length; j++) {
            float[] vec = new float[windowData.n / 2];
            for (int i = 0; i < vec.length; i++) {
                vec[i] = (long) (floorCurves[j][i] * residues[j][i]);
            }
            spectrum[j] = vec;
        }

        IMDCT.TwiddleFactors factors = new IMDCT.TwiddleFactors(windowData.n);
        for (int j = 0; j < spectrum.length; j++) {
            float[] y = IMDCT.compute(spectrum[j], windowData.n, factors);

        }

        return null;
    }


}
