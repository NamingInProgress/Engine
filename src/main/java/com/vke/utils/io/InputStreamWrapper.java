package com.vke.utils.io;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class InputStreamWrapper extends InputStream {
    protected final InputStream parent;

    public InputStreamWrapper(InputStream parent) {
        super();
        this.parent = parent;
    }

    @Override
    public int read() throws IOException {
        return parent.read();
    }

    @Override
    public int read(@NotNull byte[] b, int off, int len) throws IOException {
        return parent.read(b, off, len);
    }

    @Override
    public int available() throws IOException {
        return parent.available();
    }

    @Override
    public void close() throws IOException {
        parent.close();
    }

    @Override
    public void mark(int readlimit) {
        parent.mark(readlimit);
    }

    @Override
    public void reset() throws IOException {
        parent.reset();
    }

    @Override
    public boolean markSupported() {
        return parent.markSupported();
    }

}
