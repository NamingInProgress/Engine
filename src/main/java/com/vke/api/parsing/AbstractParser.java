package com.vke.api.parsing;

import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;

public abstract class AbstractParser<O> implements Parser<O> {
    private FileIdentifier fileIdentifier;
    private Reader reader;
    private Identifier name;

    protected SourceCursor cursor;

    @Override
    public void setSource(FileIdentifier identifier) {
        this.fileIdentifier = identifier;
    }

    @Override
    public void setSource(Reader reader, Identifier name) {
        this.reader = reader;
        this.name = name;
    }

    public void openCursor() throws IOException {
        if (fileIdentifier != null) {
            Reader reader = new InputStreamReader(fileIdentifier.openInputStream(), StandardCharsets.UTF_8);
            this.cursor = SourceCursor.ofReader(reader, fileIdentifier.toString());
        } else if (reader != null && name != null) {
            this.cursor = SourceCursor.ofReader(reader, name.toString());
        } else {
            throw new IOException("This VkeXmlParser doesnt have a source set!");
        }
    }

    public Identifier getFileName() {
        return name != null ? name : fileIdentifier.dropPrefix();
    }
}
