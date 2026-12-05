package com.vke.core.assets2.assetfile;

import com.vke.api.parsing.AbstractTokenizer;
import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.token.AssetfileT;
import com.vke.core.assets2.assetfile.token.AssetfileTT;
import com.vke.core.parsing.ParseUtils;

import java.io.IOException;

public class AssetfileTokenizer extends AbstractTokenizer<AssetfileT, AssetfileTT> {
    protected AssetfileTokenizer(SourceCursor cursor) {
        super(cursor);
    }

    @Override
    protected AssetfileT tokenize() throws IOException {
        char before = cursor.peekChar();
        boolean spaceBefore = Character.isWhitespace(before) || before == '#';
        cursor.skipWhitespaces();
        skipComments();
        cursor.skipWhitespaces();
        if (cursor.peekChar() == '\0') return null;
        cursor.mark();
        char c = cursor.nextChar();

        AssetfileT token = switch (c) {
            case '/' -> new AssetfileT(AssetfileTT.Slash);
            case '*' -> new AssetfileT(AssetfileTT.Star);
            case ':' -> new AssetfileT(AssetfileTT.Colon);
            case '+' -> new AssetfileT(AssetfileTT.Plus);
            case '\\' -> new AssetfileT(AssetfileTT.Backslash);
            case '(' -> new AssetfileT(AssetfileTT.LParen);
            case ')' -> new AssetfileT(AssetfileTT.RParen);
            case '{' -> new AssetfileT(AssetfileTT.LBrace);
            case '}' -> new AssetfileT(AssetfileTT.RBrace);
            case ',' -> new AssetfileT(AssetfileTT.Comma);
            case '|' -> new AssetfileT(AssetfileTT.Pipe);
            case '~' -> new AssetfileT(AssetfileTT.Tilde);
            default -> {
                if (c == '.' && cursor.peekChar() == '.') {
                    cursor.nextChar();
                    yield new AssetfileT(AssetfileTT.DotDot);
                }
                if (c == '"') {
                    StringBuilder builder = new StringBuilder();
                    while (cursor.peekChar() != '"') {
                        char ch = ParseUtils.escape(cursor);
                        builder.append(ch);
                    }
                    cursor.consume(1);
                    yield new AssetfileT(AssetfileTT.QuotChars, builder.toString());
                }
                cursor.reset();
                String name = collectNameNoDigitStart(".-_", true);
                yield new AssetfileT(AssetfileTT.Chars, name);
            }
        };
        token.spaceBefore = spaceBefore;
        return token;
    }

    private void skipComments() throws IOException {
        if (cursor.peekMatches("###")) {
            cursor.consume(3);
            while (!cursor.peekMatches("###")) {
                cursor.nextChar();
            }
            cursor.consume(3);
        } else if (cursor.peekChar() == '#') {
            cursor.skipUntilNewline();
        } else {
            return;
        }
        cursor.skipWhitespaces();
        skipComments();
    }
}
