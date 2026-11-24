package com.vke.api.parsing;

public interface TokenType {
    default String repr() {
        return toString();
    }
}
