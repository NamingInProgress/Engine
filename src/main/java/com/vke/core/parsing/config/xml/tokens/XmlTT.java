package com.vke.core.parsing.config.xml.tokens;

import com.vke.api.parsing.TokenType;

public enum XmlTT implements TokenType {
    LTri,
    RTri,
    QMark,
    Chars,
    ContentChars,
    QuotedChars,
    Entity,
    Colon,
    Eq,
    Slash;


    @Override
    public String repr() {
        return switch (this) {
            case LTri -> "<";
            case RTri -> ">";
            case QMark -> "?";
            case Chars -> "#CHARACTERS";
            case ContentChars -> "#CONTENT_CHARACTERS";
            case QuotedChars -> "#QUOTED_CHARACTERS";
            case Entity -> "#ENTITY";
            case Colon -> ":";
            case Eq -> "=";
            case Slash -> "/";
        };
    }
}
