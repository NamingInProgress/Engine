package com.vke.utils.io;

import java.io.IOException;
import java.io.InputStream;

public abstract class SeekableInputStream extends InputStream {
    public abstract void seek(long position) throws IOException;
    public abstract long position() throws IOException;
}
