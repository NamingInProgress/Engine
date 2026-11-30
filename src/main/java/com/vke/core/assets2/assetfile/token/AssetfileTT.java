package com.vke.core.assets2.assetfile.token;

import com.vke.api.parsing.TokenType;

public enum AssetfileTT implements TokenType {
    Colon(":"),
    Slash("/"),
    Star("*"),
    Plus("+"),
    Pipe("|"),
    Comma("|"),
    DotDot(".."),
    Backslash("\\"),
    Tilde("~"),
    Chars("#CHARACTERS"),
    QuotChars("#QUOTED_CHARACTERS"),
    LBrace("{"),
    RBrace("}"),
    LParen("("),
    RParen(")");


    private final String repr;

    AssetfileTT(String repr) {
        this.repr = repr;
    }

    @Override
    public String repr() {
        return repr;
    }
}
