package com.vke.core.parsing.config.xml.tokens;

import com.vke.api.parsing.AbstractTokenizer;
import com.vke.api.parsing.SourceCursor;

import java.io.IOException;

public class XmlTokenizer extends AbstractTokenizer<XmlT, XmlTT> {
    private Mode mode;
    private boolean inQuot;
    private char quot;

    public XmlTokenizer(SourceCursor cursor) {
        super(cursor);
        this.mode = Mode.Content;
    }

    @Override
    protected XmlT tokenize() throws IOException {
        if (cursor.peekChar() == '\0') {
            return null;
        }
        if (inQuot) {
            if (cursor.peekChar() == '&') {
                cursor.nextChar();
                return tokenizeEntity();
            }
            return tokenizeQuot(quot);
        }
        cursor.skipWhitespaces();
        handleComments();
        cursor.mark();
        char next = cursor.nextChar();
        if (mode == Mode.Head) {
            return switch (next) {
                case '<' -> new XmlT(XmlTT.LTri);
                case '>' -> {
                    mode = Mode.Content;
                    yield new XmlT(XmlTT.RTri);
                }
                case '/' -> new XmlT(XmlTT.Slash);
                case '=' -> new XmlT(XmlTT.Eq);
                case ':' -> new XmlT(XmlTT.Colon);
                case '?' -> new XmlT(XmlTT.QMark);
                case '"' -> tokenizeQuot('"');
                case '\'' -> tokenizeQuot('\'');
                default -> {
                    cursor.reset();
                    String s = collectNameNoDigitStart("-_.", true);
                    yield new XmlT(s, XmlTT.Chars);
                }
            };
        } else {
            return switch (next) {
                case '<' -> {
                    mode = Mode.Head;
                    yield new XmlT(XmlTT.LTri);
                }
                case '&' -> tokenizeEntity();
                default -> {
                    cursor.reset();
                    String content = collectWhile(c -> c != '<' && c != '&');
                    yield new XmlT(content, XmlTT.ContentChars);
                }
            };
        }
    }

    private XmlT tokenizeQuot(char quot) throws IOException {
        this.quot = quot;
        this.inQuot = true;
        StringBuilder string = new StringBuilder();
        while (true) {
            cursor.mark();
            char c = cursor.nextChar();
            if (c == quot) {
                inQuot = false;
                break;
            }
            if (c == '&') {
                cursor.reset();
                break;
            }
            string.append(c);
        }
        return new XmlT(string.toString(), XmlTT.QuotedChars);
    }

    private void handleComments() throws IOException {
        while (cursor.peekMatches("<!--")) {
            for (int i = 0; i < 3; i++) cursor.nextChar();
            while (!cursor.peekMatches("-->")) {
                cursor.nextChar();
            }
            for (int i = 0; i < 3; i++) cursor.nextChar();
            cursor.skipWhitespaces();
        }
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
                return new XmlT(resolveCharacterReference(hex, 16), inQuot ? XmlTT.QuotedChars : XmlTT.ContentChars);
            }
            //numeric entity
            String numStr = collectDigits();
            if (cursor.nextChar() != ';') {
                cursor.error_UnexpectedChar(';');
            }
            return new XmlT(resolveCharacterReference(numStr, 10), inQuot ? XmlTT.QuotedChars : XmlTT.ContentChars);
        } else {
            //text entity
            String entity = collectNameNoDigitStart("._:-", "", ";", false);
            if (cursor.nextChar() != ';') {
                cursor.error_UnexpectedChar(';');
            }
            return new XmlT(entity, XmlTT.Entity);
        }
    }

    private String resolveCharacterReference(String value, int radix) throws IOException {
        int codePoint = Integer.parseInt(value, radix);
        if (!isValidXmlCodePoint(codePoint)) {
            cursor.error_UnexpectedChar("Invalid XML entity -> " + value + " is not a valid character!");
        }
        return new String(Character.toChars(codePoint));
    }

    private boolean isValidXmlCodePoint(int cp) {
        return cp == 0x9 || cp == 0xA || cp == 0xD
                || (cp >= 0x20 && cp <= 0xD7FF)
                || (cp >= 0xE000 && cp <= 0xFFFD)
                || (cp >= 0x10000 && cp <= 0x10FFFF);
    }

    public enum Mode {
        Head,
        Content
    }
}
