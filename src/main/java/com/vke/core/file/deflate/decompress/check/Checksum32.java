package com.vke.core.file.deflate.decompress.check;

public interface Checksum32 {
    void update(byte[] bytes, int start, int length);

    int get();
}
