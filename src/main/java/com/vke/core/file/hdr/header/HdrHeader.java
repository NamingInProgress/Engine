package com.vke.core.file.hdr.header;

import com.vke.core.file.utils.DataUtils;
import com.vke.utils.iter.Iter;
import com.vke.utils.iter.helpers.option.Some;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.StringTokenizer;

public class HdrHeader {
    public final String identifier;
    public HdrFormat format;
    public HdrCoordinateSystem coordSystem;
    public float exposure = 1;
    public float sr = 1, sg = 1, sb = 1;
    public float pixaspect = 1;
    public int X, Y;
    public boolean Yfirst;

    private static String readLine(InputStream stream) throws IOException {
        StringBuilder line = new StringBuilder();
        while (true) {
            int c = stream.read();
            if (c == -1) {
                if (line.isEmpty()) {
                    return null;
                }
                return line.toString();
            }
            if (c == '\n') {
                return line.toString();
            }
            line.append((char) c);
        }
    }

    private static float[] floats(String value, int expected) throws IOException {
        float[] out = new float[expected];
        StringTokenizer tokenizer = new StringTokenizer(value, " ");
        for (int i = 0; i < expected; i++) {
            if (!tokenizer.hasMoreTokens()) {
                throw new IOException("expected " + expected + " floats but none appear after " + i + ". what are u gonna do about it anyways, your hdr file is corrupt! this mesage has to be good enough");
            }
            String tkn = tokenizer.nextToken();
            String normalized = switch (tkn.toLowerCase()) {
                case "inf", "+inf" -> "Infinity";
                case "-inf" -> "-Infinity";
                case "nan", "+nan", "-nan" -> "NaN";
                default -> tkn;
            };
            try {
                out[i] = Float.parseFloat(normalized);
            } catch (NumberFormatException e) {
                throw new IOException("Illegal float at position " + tkn + ": " + e.getMessage(), e);
            }
        }
        return out;
    }

    public HdrHeader(InputStream stream) throws IOException {
        //iter is lazy so we can use it for header here
        String magicLine = readLine(stream);
        if (magicLine == null) {
            throw new IOException(".hdr files need an identifier line.");
        }
        this.identifier = magicLine.substring(2);

        String line;
        while ((line = readLine(stream)) != null) {
            if (line.isEmpty()) {
                break;
            }

            //im not gonna write a fucking tokenizer for this shit, thisll do
            int eqIdx = line.indexOf('=');
            if (eqIdx > 0) {
                String assignment = line.substring(0, eqIdx).trim().toUpperCase();
                String value = line.substring(eqIdx + 1).trim();

                switch (assignment) {
                    case "FORMAT" -> this.format = HdrFormat.ofString(value);
                    case "EXPOSURE" -> {
                        exposure *= floats(value, 1)[0];
                    }
                    case "COLORCORR" -> {
                        float[] f = floats(value, 3);
                        sr = f[0];
                        sg = f[1];
                        sb = f[2];
                    }
                    case "PIXASPECT" -> {
                        pixaspect = floats(value, 1)[0];
                    }
                }
            }
        }

        String resolution = readLine(stream);
        if (resolution == null) {
            throw new IOException("Missing resolution line!");
        }
        StringTokenizer tokenizer = new StringTokenizer(resolution, " ");
        String[] resVals = new String[4];
        for (int i = 0; i < 4; i++) {
            if (!tokenizer.hasMoreTokens()) {
                throw new IOException("malformed resolution line, has only " + i + " components!");
            }
            String val = tokenizer.nextToken();
            resVals[i] = val;
        }

        Label l1 = parseLabel(resVals, 0);
        Label l2 = parseLabel(resVals, 2);

        //if it works it works
        String name = l1.toString() + l2;
        coordSystem = HdrCoordinateSystem.valueOf(name);

        X = l1.X ? l1.value : l2.value;
        Y = l1.X ? l2.value : l1.value;
        Yfirst = !l1.X;

        if (format == null) {
            format = HdrFormat.RGBE;
        }
    }

    private static Label parseLabel(String[] vals, int off) throws IOException {
        String label = vals[off];
        char sign = label.charAt(0);
        char axis = label.charAt(1);
        if (sign != '-' && sign != '+') throw new IOException("malformed resolution line, illegal sign " + sign);
        if (axis != 'X' && axis != 'Y') throw new IOException("malformed resolution line, illegal axis " + axis);
        try {
            int value = Integer.parseInt(vals[off + 1]);
            return new Label(axis == 'X', sign == '-', value);
        } catch (NumberFormatException e) {
            throw new IOException("malformed resolution line, illegal int " + e.getMessage());
        }
    }

    public record Label(boolean X, boolean flip, int value) {
        @Override
        public @NotNull String toString() {
            return (flip ? "N" : "P") + (X ? 'X' : 'Y');
        }
    }
}
