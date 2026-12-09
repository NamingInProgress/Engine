package com.vke.core.file.ogg.vorbis.header.setup.huffman;

import com.vke.core.file.deflate.decompress.huffman.Code;
import com.vke.core.file.ogg.vorbis.header.setup.Codeword;

public class VorbisHMCodeGenerator {
    public static Code[] generateVorbisCodes(Codeword[] codewords) {
        Code[] codes = new Code[codewords.length];

        int[] nextCode = new int[33];

        for (int i = 0; i < codewords.length; i++) {
            int len = codewords[i].length();
            if (codewords[i].unused()) {
                codes[i] = new Code(0, 0, i);
                continue;
            }

            int code = nextCode[len];
            codes[i] = new Code(code, len, i);

            claimShorter(nextCode, len);
            pruneLonger(nextCode, len, code);
        }
        return codes;
    }

    private static void claimShorter(int[] nextCode, int len) {
        for (int j = len; j > 0; j--) {
            if ((nextCode[j] & 1) != 0) {
                if (j == 1) {
                    nextCode[1]++;
                } else {
                    nextCode[j] = nextCode[j - 1] << 1;
                }
                return;
            }
            nextCode[j]++;
        }
    }

    private static void pruneLonger(int[] nextCode, int len, int claimed) {
        int parent = claimed;
        for (int j = len + 1; j <= 32; j++) {
            if ((nextCode[j] >>> 1) != parent) {
                return;
            }
            parent = nextCode[j];
            nextCode[j] = nextCode[j - 1] << 1;
        }
    }
}