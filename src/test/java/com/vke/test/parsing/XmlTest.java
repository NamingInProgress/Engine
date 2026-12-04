package com.vke.test.parsing;

import com.vke.api.parsing.SourceCursor;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.XmlParser;
import com.vke.core.Identifier;
import com.vke.core.parsing.config.xml.VkeXmlParser;
import com.vke.core.parsing.config.xml.tokens.XmlT;
import com.vke.core.parsing.config.xml.tokens.XmlTokenizer;

import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class XmlTest {
    static void main(String[] args) throws IOException {
        XmlParser parser = new VkeXmlParser();
        parser.setSource(new FileReader("test.xml"), Identifier.of("test.xml"));
        XmlDocument doc = parser.parse(null);
        System.out.println(doc);
    }
}
