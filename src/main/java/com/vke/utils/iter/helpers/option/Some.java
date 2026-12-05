package com.vke.utils.iter.helpers.option;

public record Some<T>(T val) implements Option<T> {
    @Override
    public boolean isSome() {
        return true;
    }
}
