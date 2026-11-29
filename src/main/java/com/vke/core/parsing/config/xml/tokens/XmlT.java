package com.vke.core.parsing.config.xml.tokens;

import com.vke.api.parsing.Token;

public class XmlT implements Token<XmlTT> {
    //for entities
    private final String content;
    private final XmlTT tt;

    public XmlT(XmlTT tt) {
        this(null, tt);
    }

    public XmlT(String content, XmlTT tt) {
        this.content = content;
        this.tt = tt;
    }


    public String getContent() {
        return content;
    }

    @Override
    public XmlTT getTokenType() {
        return tt;
    }

    private String formatEntity() {
        return "&" + content + ';';
    }

    @Override
    public String toString() {
        return switch (tt) {
            case Chars -> content;
            case Entity -> formatEntity();
            default -> tt.repr();
        };
    }
}
