package com.vke.test.parsing;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.parsing.config.xml.tokens.XmlT;
import com.vke.core.parsing.config.xml.tokens.XmlTokenizer;

import java.io.FileReader;
import java.io.IOException;
import java.util.List;

public class XmlTokenTest {
    static void main() throws IOException {
        SourceCursor cursor = SourceCursor.ofReader(new FileReader("test.xml"), "test.xml");
        XmlTokenizer tokenizer = new XmlTokenizer(cursor);
        List<XmlT> tokens = tokenizer.collectTokens();
        for (XmlT token : tokens) {
            System.out.println(token);
        }
    }
}
