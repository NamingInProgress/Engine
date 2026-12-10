package com.vke.core.file.ogg.vorbis.data.floor;

import com.vke.core.file.io.bit.input.BitInputStream;
import com.vke.core.file.ogg.vorbis.header.IdentHeader;
import com.vke.core.file.ogg.vorbis.header.VorbisPCMInfoExtension;
import com.vke.core.file.ogg.vorbis.header.setup.Mapping;
import com.vke.core.file.ogg.vorbis.header.setup.SetupHeader;

import java.io.IOException;

public class FloorCurveDecoder {
    final IdentHeader ident;
    final SetupHeader setup;

    public FloorCurveDecoder(VorbisPCMInfoExtension info) {
        this.ident = info.identHeader();
        this.setup = info.setupHeader();
    }

    public FloorCurveData[] decodeCurves(Mapping mapping, BitInputStream stream) throws IOException {
        FloorCurveData[] curves = new FloorCurveData[ident.channels];
        for (int i = 0; i < ident.channels; i++) {
            curves[i] = new FloorCurveData(setup, mapping, stream, i);
        }
        return curves;
    }
}
