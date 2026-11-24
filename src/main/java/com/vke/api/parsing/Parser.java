package com.vke.api.parsing;

import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;

import java.io.*;
import java.nio.charset.StandardCharsets;

public interface Parser<O> {
    void setSource(FileIdentifier identifier);
    void setSource(Reader reader, Identifier name);

    default void setSource(byte[] bytes, Identifier name) {
        setSource(bytes, 0, bytes.length, name);
    }

    default void setSource(byte[] bytes, int start, int length, Identifier name) {
        setSource(new InputStreamReader(new ByteArrayInputStream(bytes, start, length), StandardCharsets.UTF_8), name);
    }

    default void setSource(char[] chars, Identifier name) {
        setSource(chars, 0, chars.length, name);
    }

    default void setSource(char[] chars, int start, int length, Identifier name) {
        setSource(new CharArrayReader(chars, start, length), name);
    }

    default void setSource(String string, Identifier name) {
        setSource(new StringReader(string), name);
    }

    O parse(Context context) throws IOException;
}
