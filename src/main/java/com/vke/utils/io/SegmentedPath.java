package com.vke.utils.io;

import java.nio.file.Path;
import java.util.Arrays;
import java.util.Objects;
import java.util.StringJoiner;
import java.util.regex.Pattern;

public final class SegmentedPath {
    public static final SegmentedPath EMPTY_DOT = new SegmentedPath(new String[0], 0, 0, ".");
    public static final SegmentedPath EMPTY_SLASH = new SegmentedPath(new String[0], 0, 0, "/");

    private final String[] parts;
    private final int start;
    private final int length;
    private final String delimiter;

    private String cachedToString;
    private int cachedHash;
    private boolean hashComputed;

    public SegmentedPath(String[] parts) {
        this(parts, ".");
    }

    public SegmentedPath(String[] parts, String delimiter) {
        Objects.requireNonNull(parts, "parts");
        Objects.requireNonNull(delimiter, "delimiter");
        this.parts = parts.clone();
        this.start = 0;
        this.length = this.parts.length;
        this.delimiter = delimiter;
    }

    private SegmentedPath(String[] parts, int start, int length, String delimiter) {
        this.parts = parts;
        this.start = start;
        this.length = length;
        this.delimiter = delimiter;
    }

    public SegmentedPath(String literal) {
        this(literal, ".");
    }

    public SegmentedPath(String literal, String delimiter) {
        this.parts = literal.isEmpty() ? new String[0] : literal.split(Pattern.quote(delimiter), -1);
        this.start = 0;
        this.length = this.parts.length;
        this.delimiter = delimiter;
    }

    public static SegmentedPath ofPath(Path path) {
        int count = path.getNameCount();
        String[] parts = new String[count];
        for (int i = 0; i < count; i++) {
            parts[i] = path.getName(i).toString();
        }
        return new SegmentedPath(parts, 0, count, "/");
    }

    public String[] getParts() {
        return Arrays.copyOfRange(parts, start, start + length);
    }

    public String partAt(int index) {
        return parts[start + index];
    }

    public String first() {
        return length > 0 ? parts[start] : null;
    }

    public String last() {
        return length > 0 ? parts[start + length - 1] : null;
    }

    public boolean isEmpty() {
        return length == 0;
    }

    public int length() {
        return length;
    }

    public SegmentedPath fromIndex(int start) {
        if (start < 0) {
            throw new IllegalArgumentException("start < 0: " + start);
        }
        if (start >= length) {
            return emptyWithDelimiter();
        }
        if (start == 0) {
            return this;
        }
        return new SegmentedPath(parts, this.start + start, length - start, delimiter);
    }

    public SegmentedPath removeLast() {
        if (length <= 0) {
            throw new IllegalStateException("Cannot removeLast from empty SegmentedPath");
        }
        if (length == 1) {
            return emptyWithDelimiter();
        }
        return new SegmentedPath(parts, start, length - 1, delimiter);
    }

    public SegmentedPath extend(String part) {
        Objects.requireNonNull(part, "part");
        int newLength = length + 1;
        String[] nextBacking = new String[newLength];
        if (length > 0) {
            System.arraycopy(parts, start, nextBacking, 0, length);
        }
        nextBacking[length] = part;
        return new SegmentedPath(nextBacking, 0, newLength, delimiter);
    }

    /// Resolves the suffix of fullPath that is not a prefix of this
    public SegmentedPath relativeTo(SegmentedPath fullPath) {
        Objects.requireNonNull(fullPath, "fullPath");
        if (this.length > fullPath.length) {
            return null;
        }
        for (int i = 0; i < this.length; i++) {
            if (!Objects.equals(this.parts[this.start + i], fullPath.parts[fullPath.start + i])) {
                return null;
            }
        }
        return fullPath.fromIndex(this.length);
    }

    private SegmentedPath emptyWithDelimiter() {
        if (".".equals(delimiter)) {
            return EMPTY_DOT;
        }
        if ("/".equals(delimiter)) {
            return EMPTY_SLASH;
        }
        return new SegmentedPath(new String[0], 0, 0, delimiter);
    }

    @Override
    public String toString() {
        String s = cachedToString;
        if (s != null) {
            return s;
        }
        if (length == 0) {
            s = "";
        } else if (length == 1) {
            s = parts[start];
        } else {
            StringJoiner joiner = new StringJoiner(delimiter);
            for (int i = 0; i < length; i++) {
                joiner.add(parts[start + i]);
            }
            s = joiner.toString();
        }
        cachedToString = s;
        return s;
    }

    //idk gemini did this i trust the ai
    @Override
    public int hashCode() {
        if (hashComputed) {
            return cachedHash;
        }
        int h = 1;
        for (int i = 0; i < length; i++) {
            String p = parts[start + i];
            h = 31 * h + (p == null ? 0 : p.hashCode());
        }
        h = 31 * h + delimiter.hashCode();
        cachedHash = h;
        hashComputed = true;
        return h;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof SegmentedPath other)) return false;
        if (this.length != other.length || !this.delimiter.equals(other.delimiter)) {
            return false;
        }
        for (int i = 0; i < length; i++) {
            if (!Objects.equals(this.parts[this.start + i], other.parts[other.start + i])) {
                return false;
            }
        }
        return true;
    }
}