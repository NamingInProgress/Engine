package com.vke.core.parsing.config.xml;

import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.XmlParser;
import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.api.parsing.SourceCursor;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

public class VkeXmlParser implements XmlParser {
    private FileIdentifier fileIdentifier;
    private Reader reader;
    private Identifier name;

    private final HashMap<CharSequence, CharSequence> externalEntities;

    private SourceCursor cursor;

    public VkeXmlParser() {
        this.externalEntities = new HashMap<>();
    }

    @Override
    public void setSource(FileIdentifier identifier) {
        this.fileIdentifier = identifier;
    }

    @Override
    public void setSource(Reader reader, Identifier name) {
        this.reader = reader;
        this.name = name;
    }

    @Override
    public void setExternalEntities(Map<? extends CharSequence, ? extends CharSequence> entities) {
        this.externalEntities.putAll(entities);
    }

    @Override
    public XmlDocument parse(Context context) throws IOException {
        if (fileIdentifier != null) {
            Reader reader = new InputStreamReader(fileIdentifier.openInputStream(), StandardCharsets.UTF_8);
            this.cursor = SourceCursor.ofReader(reader, fileIdentifier.toString());
        } else if (reader != null && name != null) {
            this.cursor = SourceCursor.ofReader(reader, name.toString());
        } else {
            throw new IOException("This VkeXmlParser doesnt have a source set!");
        }



        return null;
    }
}
