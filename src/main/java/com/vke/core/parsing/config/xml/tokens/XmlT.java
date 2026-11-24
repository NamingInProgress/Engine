package com.vke.core.parsing.config.xml.tokens;

import com.vke.api.parsing.Token;

public class XmlT implements Token<XmlTT> {
    //for entities
    private final String namespace;
    private final String content;
    private final XmlTT tt;

    public XmlT(XmlTT tt) {
        this(null, tt);
    }

    public XmlT(String content, XmlTT tt) {
        this(null, content, tt);
    }

    public XmlT(String namespace, String content, XmlTT tt) {
        this.namespace = namespace;
        this.content = content;
        this.tt = tt;
    }

    public boolean hasNamespace() {
        return namespace != null;
    }

    public String getNamespace() {
        return namespace;
    }

    public String getContent() {
        return content;
    }

    @Override
    public XmlTT getTokenType() {
        return tt;
    }

    private String formatEntity() {
        StringBuilder builder = new StringBuilder("&");
        if (hasNamespace()) {
            builder.append(namespace).append(':');
        }
        builder.append(content).append(';');
        return builder.toString();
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
