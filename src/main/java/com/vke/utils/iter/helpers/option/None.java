package com.vke.utils.iter.helpers.option;

public record None<T>() implements Option<T> {
    @Override
    public boolean isSome() {
        return false;
    }
}
