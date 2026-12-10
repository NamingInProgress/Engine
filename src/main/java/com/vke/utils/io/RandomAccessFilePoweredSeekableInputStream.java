package com.vke.utils.io;

import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.io.RandomAccessFile;

public class RandomAccessFilePoweredSeekableInputStream extends SeekableInputStream{
    private final RandomAccessFile file;
    private long marker = -1;

    public RandomAccessFilePoweredSeekableInputStream(RandomAccessFile file) {
        this.file = file;
    }

    @Override
    public void seek(long position) throws IOException {
        file.seek(position);
    }

    @Override
    public long position() throws IOException {
        return file.getFilePointer();
    }

    @Override
    public int read() throws IOException {
        return file.read();
    }

    @Override
    public int read(@NotNull byte[] b, int off, int len) throws IOException {
        return file.read(b, off, len);
    }

    @Override
    public void close() throws IOException {
        file.close();
    }

    @Override
    public int available() throws IOException {
        try {
            return Math.toIntExact(file.length() - position());
        } catch (ArithmeticException ignore) {
            return Integer.MAX_VALUE;
        }
    }

    @Override
    public long skip(long n) throws IOException {
        long pos = position();
        file.seek(pos + n);
        return position() - pos;
    }

    @Override
    public boolean markSupported() {
        return true;
    }

    @Override
    @SuppressWarnings("all")
    public void mark(int readlimit) {
        try {
            marker = position();
        } catch (IOException e) {
            System.err.println("Couldnt mark this " + getClass().getSimpleName() + ", because the following exception was thrown.");
            //fuck u intelliJ look above and appreciate my robust logging
            e.printStackTrace();
            marker = -1;
        }
    }

    @Override
    public void reset() throws IOException {
        if (marker == -1) {
            throw new IOException("No marker set before or the mark() failed with an IOException, but the java api is so awesome that im not allowed to throw it :/");
        }
        seek(marker);
        marker = -1;
    }
}
