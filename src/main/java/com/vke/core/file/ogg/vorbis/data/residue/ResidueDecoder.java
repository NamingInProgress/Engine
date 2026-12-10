package com.vke.core.file.ogg.vorbis.data.residue;

import com.vke.core.file.io.bit.input.BitInputStream;
import com.vke.core.file.ogg.vorbis.data.window.WindowData;
import com.vke.core.file.ogg.vorbis.header.IdentHeader;
import com.vke.core.file.ogg.vorbis.header.VorbisPCMInfoExtension;
import com.vke.core.file.ogg.vorbis.header.setup.Codebook;
import com.vke.core.file.ogg.vorbis.header.setup.Mapping;
import com.vke.core.file.ogg.vorbis.header.setup.Residue;
import com.vke.core.file.ogg.vorbis.header.setup.SetupHeader;

import java.io.IOException;
import java.util.Arrays;

public class ResidueDecoder {
    private final IdentHeader ident;
    private final SetupHeader setup;

    public ResidueDecoder(VorbisPCMInfoExtension info) {
        this.ident = info.identHeader();
        this.setup = info.setupHeader();
    }

    public void decodeResidues(Mapping mapping, boolean[] noResidue, WindowData windowData, BitInputStream stream, float[][] dst) throws IOException {
        int n2 = windowData.n / 2;
        for (int i = 0; i < mapping.submaps(); i++) {
            int chCount = 0;
            int[] submapChannels = new int[ident.channels];
            for (int j = 0; j < ident.channels; j++) {
                int submapOfChannel = (mapping.mux() != null && mapping.mux().length > 0) ? mapping.mux()[j] : 0;
                if (submapOfChannel == i) {
                    submapChannels[chCount++] = j;
                }
            }
            boolean[] doNotDecode = new boolean[chCount];

            int ch = 0;
            for (int chIdx = 0; chIdx < chCount; chIdx++) {
                int j = submapChannels[chIdx];
                Arrays.fill(dst[j], 0, n2, 0);
                if (noResidue[j]) {
                    doNotDecode[ch] = true;
                }
                ch++;
            }
            int residueNumber = mapping.residue()[i];
            decodeVectors(chCount, residueNumber, doNotDecode, windowData, stream, dst, submapChannels);
        }
    }

    private void decodeVectors(int nch, int residueNumber, boolean[] doNotDecode, WindowData windowData, BitInputStream stream, float[][] dst, int[] submapChannels) throws IOException {
        int n2 = windowData.n / 2;

        Residue residue = setup.residues[residueNumber];
        int type = residue.type();
        int actualSize = n2;
        if (type == 2) {
            actualSize = actualSize * nch;
        }
        int limitBegin = Math.min(residue.begin(), actualSize);
        int limitEnd = Math.min(residue.end(), actualSize);
        Codebook classbook = setup.codebooks[residue.classbook()];
        int classwordsPerCodeword = classbook.dimensions;
        int nToRead = limitEnd - limitBegin;
        int partitionsToRead = nToRead / residue.partitionSize();

        if (nToRead == 0) return;

        boolean interleaved = type == 2;
        int codedChannels = interleaved ? 1 : nch;
        int codedLength = interleaved ? n2 * nch : n2;

        boolean[] skip = doNotDecode;
        if (interleaved) {
            boolean allSkipped = true;
            for (boolean flag : doNotDecode) {
                if (!flag) {
                    allSkipped = false;
                }
            }
            skip = new boolean[]{allSkipped};
        }

        int allocSize = ((partitionsToRead + classwordsPerCodeword - 1) / classwordsPerCodeword) * classwordsPerCodeword;
        int[][] classifications = new int[codedChannels][];
        for (int j = 0; j < codedChannels; j++) {
            classifications[j] = new int[allocSize];
        }

        for (int pass = 0; pass < 8; pass++) {
            int partitionCount = 0;
            while (partitionCount < partitionsToRead) {
                if (pass == 0) {
                    for (int j = 0; j < codedChannels; j++) {
                        if (!skip[j]) {
                            int tmp = classbook.getSymbolDecoder().decodeSymbol(stream);
                            for (int i = classwordsPerCodeword - 1; i >= 0; i--) {
                                classifications[j][i + partitionCount] = tmp % residue.classifications();
                                tmp /= residue.classifications();
                            }
                        }
                    }
                }
                for (int i = 0; i < classwordsPerCodeword && partitionCount < partitionsToRead; i++) {
                    for (int j = 0; j < codedChannels; j++) {
                        float[] target = dst[submapChannels[j]];
                        if (!skip[j]) {
                            int vqclass = classifications[j][partitionCount];
                            int vqbookIdx = residue.books()[vqclass][pass];

                            if (vqbookIdx < 0) continue;
                            Codebook vqbook = setup.codebooks[vqbookIdx];
                            if (vqbook != null && vqbook.entries != 0) {
                                switch (type) {
                                    case 0 -> {
                                        int offset = limitBegin + partitionCount * residue.partitionSize();
                                        int dim = vqbook.dimensions;
                                        int step = residue.partitionSize() / dim;
                                        for (int s = 0; s < step; s++) {
                                            float[] vqVec = vqbook.decodeVQ(stream);
                                            for (int d = 0; d < dim; d++) {
                                                int targetIdx = offset + s + d * step;
                                                target[targetIdx] += vqVec[d];
                                            }
                                        }
                                    }
                                    case 1 -> {
                                        int base = limitBegin + partitionCount * residue.partitionSize();
                                        int partitionEnd = Math.min(base + residue.partitionSize(), n2);
                                        int vectorsToDecode = (residue.partitionSize() + vqbook.dimensions - 1) / vqbook.dimensions;
                                        for (int k = 0; k < vectorsToDecode; k++) {
                                            float[] vqVec = vqbook.decodeVQ(stream);
                                            for (int d = 0; d < vqVec.length && base + k * vqbook.dimensions + d < partitionEnd; d++) {
                                                target[base + k * vqbook.dimensions + d] += vqVec[d];
                                            }
                                        }
                                    }
                                    case 2 -> {
                                        int base = limitBegin + partitionCount * residue.partitionSize();
                                        int partitionEnd = Math.min(base + residue.partitionSize(), codedLength);
                                        int vectorsToDecode = (residue.partitionSize() + vqbook.dimensions - 1) / vqbook.dimensions;
                                        for (int k = 0; k < vectorsToDecode; k++) {
                                            float[] vqVec = vqbook.decodeVQ(stream);
                                            for (int d = 0; d < vqVec.length && base + k * vqbook.dimensions + d < partitionEnd; d++) {
                                                int targetIdx = base + k * vqbook.dimensions + d;
                                                dst[submapChannels[targetIdx % nch]][targetIdx / nch] += vqVec[d];
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                    partitionCount++;
                }
            }
        }
    }
}
