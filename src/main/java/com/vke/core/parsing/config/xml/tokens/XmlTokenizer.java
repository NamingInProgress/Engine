package com.vke.core.parsing.config.xml.tokens;

import com.vke.api.parsing.AbstractTokenizer;
import com.vke.api.parsing.SourceCursor;

import java.io.IOException;

public class XmlTokenizer extends AbstractTokenizer<XmlT, XmlTT> {
    protected XmlTokenizer(SourceCursor cursor) {
        super(cursor);
    }

    @Override
    protected XmlT tokenize() throws IOException {
        cursor.skipWhitespaces();
        char next = cursor.nextChar();
        return switch (next) {
            case '<' -> new XmlT(XmlTT.LTri);
            case '>' -> new XmlT(XmlTT.RTri);
            case '/' -> new XmlT(XmlTT.Slash);
            case '=' -> new XmlT(XmlTT.Eq);
            case ':' -> new XmlT(XmlTT.Colon);
            case '?' -> new XmlT(XmlTT.QMark);
            case '&' -> tokenizeEntity();

            default -> null;
        };
    }

    private XmlT tokenizeEntity() throws IOException {
        char next = cursor.nextChar();
        if (next == '#') {
            char maybeXx = cursor.peekChar();
            if (maybeXx == 'x' || maybeXx == 'X') {
                cursor.nextChar();
                //numeric hex entity
                String hex = collectIgnoreCase("0123456789abcdef");
                if (cursor.nextChar() != ';') {
                    cursor.error_UnexpectedChar(';');
                }
            }
            //numeric entity
            String numStr = collectDigits();
            if (cursor.nextChar() != ';') {
                cursor.error_UnexpectedChar(';');
            }
        } else {
            //text entity
            String entity = collectNameNoDigitStart("._:-", "", ";");
            if (cursor.nextChar() != ';') {
                cursor.error_UnexpectedChar(';');
            }
            return new XmlT();
        }
    }
}
