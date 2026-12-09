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
    private final Mapping mapping;

    public ResidueDecoder(VorbisPCMInfoExtension info, Mapping mapping) {
        this.ident = info.identHeader();
        this.setup = info.setupHeader();
        this.mapping = mapping;
    }

    public float[][] decodeResidues(boolean[] noResidue, WindowData windowData, BitInputStream stream) throws IOException {
        float[][] residueVectors = new float[ident.channels][];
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
                if (noResidue[j]) {
                    doNotDecode[ch] = true;
                }
                ch++;
            }
            int residueNumber = mapping.residue()[i];
            float[][] vectors = decodeVectors(chCount, residueNumber, doNotDecode, windowData, stream);
            ch = 0;

            for (int chIdx = 0; chIdx < chCount; chIdx++) {
                int j = submapChannels[chIdx];
                residueVectors[j] = vectors[ch];
                ch++;
            }
        }
        return residueVectors;
    }

    private float[][] decodeVectors(int nch, int residueNumber, boolean[] doNotDecode, WindowData windowData, BitInputStream stream) throws IOException {
        float[][] vectors = new float[nch][];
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

        for (int i = 0; i < nch; i++) {
            vectors[i] = new float[n2];
        }

        if (nToRead == 0) return vectors;

        int allocSize = ((partitionsToRead + classwordsPerCodeword - 1) / classwordsPerCodeword) * classwordsPerCodeword;
        int[][] classifications = new int[nch][];
        for (int j = 0; j < nch; j++) {
            classifications[j] = new int[allocSize];
        }

        for (int pass = 0; pass < 8; pass++) {
            int partitionCount = 0;
            while (partitionCount < partitionsToRead) {
                if (pass == 0) {
                    for (int j = 0; j < nch; j++) {
                        if (!doNotDecode[j]) {
                            int tmp = classbook.getSymbolDecoder().decodeSymbol(stream);
                            for (int i = classwordsPerCodeword - 1; i >= 0; i--) {
                                classifications[j][i + partitionCount] = tmp % residue.classifications();
                                tmp /= residue.classifications();
                            }
                        }
                    }
                }
                for (int i = 0; i < classwordsPerCodeword && partitionCount < partitionsToRead; i++) {
                    for (int j = 0; j < nch; j++) {
                        if (!doNotDecode[j]) {
                            int vqclass = classifications[j][partitionCount];
                            int vqbookIdx = residue.books()[vqclass][pass];
                            if (vqbookIdx < 0) continue;

                            Codebook vqbook = setup.codebooks[vqbookIdx];
                            //spec says if not unused??? appearently this is correct
                            if (vqbook != null && vqbook.entries != 0) {
                                float[] vqVec = vqbook.decodeVQ(stream);
                                switch (type) {
                                    case 0 -> {
                                        int offset = limitBegin + partitionCount * residue.partitionSize();
                                        int dim = vqVec.length;
                                        int step = residue.partitionSize() / dim;
                                        for (int s = 0; s < step; s++) {
                                            for (int d = 0; d < dim; d++) {
                                                int targetIdx = offset + s + d * step;
                                                if (targetIdx < n2) {
                                                    vectors[j][targetIdx] += vqVec[d];
                                                }
                                            }
                                        }
                                    }
                                    case 1 -> {
                                        int base = limitBegin + partitionCount * residue.partitionSize();
                                        for (int k = 0; k < vqVec.length && base + k < n2; k++) {
                                            vectors[j][base + k] += vqVec[k];
                                        }
                                    }
                                    case 2 -> {
                                        int interleaveIdx = limitBegin + partitionCount * residue.partitionSize();
                                        for (int k = 0; k < vqVec.length; k++) {
                                            int idx = interleaveIdx + k;
                                            int chIdx = idx % nch;
                                            int binIdx = idx / nch;
                                            if (binIdx < n2 && !doNotDecode[chIdx]) {
                                                vectors[chIdx][binIdx] += vqVec[k];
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

        return vectors;
    }
}
