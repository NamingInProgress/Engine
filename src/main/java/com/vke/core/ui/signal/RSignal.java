package com.vke.core.ui.signal;

import java.util.function.Function;

public interface RSignal<T> {
    T get();

    <U> RSignal<U> map(Function<T, U> mapper);
}
