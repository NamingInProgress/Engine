package com.vke.core.file.decoders;

import com.vke.api.file.DecodeException;
import com.vke.api.file.Decoder;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.XmlParser;
import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.parsing.config.xml.VkeXmlParser;
import com.vke.utils.Utils;

import java.io.InputStream;
import java.io.InputStreamReader;

public class XmlDecoder implements Decoder<XmlDocument> {
    public static final String KEY = "xml";

    @Override
    public XmlDocument decode(Context context, FileIdentifier identifier) throws DecodeException {
        XmlParser parser = new VkeXmlParser();
        parser.setSource(identifier);
        return Utils.chainExceptions(() -> parser.parse(context));
    }

    @Override
    public XmlDocument decode(Context context, InputStream input) throws DecodeException {
        XmlParser parser = new VkeXmlParser();
        parser.setSource(new InputStreamReader(input), Identifier.of("<inputstream>"));
        return Utils.chainExceptions(() -> parser.parse(context));
    }
}
