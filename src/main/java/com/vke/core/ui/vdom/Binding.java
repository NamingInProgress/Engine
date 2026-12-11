package com.vke.core.ui.vdom;

import com.vke.core.ui.signal.RSignal;

public sealed interface Binding<T> {
    record Const<T>(T value) implements Binding<T> {}
    record Reactive<T>(RSignal<T> signal) implements Binding<T> {}

    static <T> Binding<T> of(RSignal<T> value) {
        return new Reactive<>(value);
    }

    static <T> Binding<T> of(T value) {
        return new Const<>(value);
    }
}
