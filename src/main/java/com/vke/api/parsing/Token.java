package com.vke.api.parsing;

public interface Token<TT extends TokenType> {
    TT getTokenType();
}
