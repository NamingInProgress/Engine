package com.vke.api.parsing;

import com.vke.utils.Infallible;
import org.jetbrains.annotations.NotNull;

import java.io.CharArrayWriter;
import java.io.IOException;
import java.io.Reader;
import java.util.Arrays;

public class SourceCursor {
    private static final int ERROR_HISTORY_SIZE = 100;
    private final char[] source;
    private State st;
    private State marker;
    private String filename;

    private String errorMessage;

    public SourceCursor(char[] source, int index) {
        this.source = source;
        this.st = new State(this);
        st.index = index;
    }

    public SourceCursor(char[] source, int index, String filename) {
        this.source = source;
        this.st = new State(this);
        st.filename = filename;
        st.index = index;
        this.filename = filename;
    }

    public static SourceCursor ofReader(Reader reader, String filename) throws IOException {
        CharArrayWriter writer = new CharArrayWriter();
        reader.transferTo(writer);
        return new SourceCursor(writer.toCharArray(), 0, filename);
    }

    public char nextChar() throws IOException {
        if (st.index >= source.length) {
            error_EndOfFile();
        }
        st.onChar();
        return source[st.index++];
    }

    public char peekChar() {
        return peekChar(0);
    }

    public char peekChar(int dist) {
        if (st.index + dist >= source.length) return '\0';
        return source[st.index + dist];
    }

    public void skipWhitespaces() throws IOException {
        skipWhitespaces(true);
    }

    public void skipWhitespaces(boolean includeNewlines) throws IOException {
        while (true) {
            char p = peekChar();
            if (Character.isWhitespace(p)) {
                if (!includeNewlines && p == '\n') {
                    break;
                }
                if (!includeNewlines && p == '\r') {
                    char bn = nextChar();
                    if (bn != '\n') {
                        error_UnexpectedChar("expected a \\n");
                    }
                    break;
                }
                nextChar();
            } else {
                break;
            }
        }
    }

    public void mark() {
        this.marker = new State(this);
        marker.index = st.index;
        marker.col = st.col;
        marker.row = st.row;
        marker.filename = st.filename;
    }

    public void reset() {
        this.st = marker;
        if (st == null) {
            st = new State(this);
        }
    }

    @SuppressWarnings("all")
    public @NotNull Infallible error_UnexpectedChar(char... expected) throws IOException {
        errorMessage = String.format("Found '%s', expected: %s", st.cursor.source[st.index], Arrays.toString(expected));
        buildError();
        return Infallible.loop();
    }

    @SuppressWarnings("all")
    public @NotNull Infallible error_UnexpectedChar(String expected) throws IOException {
        errorMessage = String.format("Found '%s' -> %s", st.cursor.source[st.index], expected);
        buildError();
        return Infallible.loop();
    }

    @SuppressWarnings("all")
    public @NotNull Infallible error_EndOfFile() throws IOException {
        errorMessage = "Unexpected end of file reached, more content is required to continue parsing.";
        buildError();
        return Infallible.loop();
    }

    @SuppressWarnings("all")
    public @NotNull Infallible error(String msg) throws IOException {
        errorMessage = msg;
        buildError();
        return Infallible.loop();
    }

    private void buildError() throws IOException {
        String main;
        if (filename != null) {
            main = String.format("%s [%d:%d] Error: %s", filename, st.row, st.col, errorMessage);
        } else {
            main = String.format("[%d:%d] Error: %s", st.row, st.col, errorMessage);
        }
        String history = st.buildHistory();
        String message;
        if (st.index >= ERROR_HISTORY_SIZE) {
            message = String.format("%s%n'...%s' <<< HERE", main, history);
        } else {
            message = String.format("%s%n'%s' <<< HERE", main, history);
        }
        throw new IOException(message);
    }

    public boolean peekMatches(String match) {
        return peekMatches(0, match);
    }

    public boolean peekMatches(int dist, String match) {
        for (int i = 0; i < match.length(); i++) {
            if (peekChar(dist + i) != match.charAt(i)) {
                return false;
            }
        }
        return true;
    }

    public void consume(int n) throws IOException {
        for (int i = 0; i < n; i++) {
            nextChar();
        }
    }

    public State copyState() {
        return st.copy();
    }

    public void skipUntilNewline() throws IOException {
        while (peekChar() != '\n' && peekChar() != '\r') {
            if (peekChar() == '\0') break;
            nextChar();
        }
        while (peekChar() == '\n' || peekChar() == '\r') {
            if (peekChar() == '\0') break;
            nextChar();
        }
    }

    public int getLine() {
        return st.row;
    }

    public static class State {
        private final SourceCursor cursor;
        private int index;
        private int col, row;
        private String filename;

        private State(SourceCursor cursor) {
            this.cursor = cursor;
            this.col = 0;
            this.row = 1;
        }

        private void onChar() {
            if (cursor.source[index] == '\n') {
                row++;
                col = 1;
            } else {
                col++;
            }
        }

        public String buildHistory() {
            int histStart = Math.max(0, index - ERROR_HISTORY_SIZE);
            return new String(cursor.source, histStart, index - histStart);
        }

        public String createPositionDescription() {
            return String.format("%s [%d:%d]", filename, row, col);
        }

        public String createExceptionMessage(String message) {
            return String.format("%s [%d:%d]: %s%n%s <<< HERE", filename, row, col, message, buildHistory());
        }

        public State copy() {
            State copy = new State(cursor);
            copy.col = col;
            copy.row = row;
            copy.index = index;
            copy.filename = filename;
            return copy;
        }
    }
}
