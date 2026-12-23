package com.vke.core.ui.vdom;

import com.vke.core.ui.signal.RSignal;
import com.vke.utils.types.Into;

public sealed interface Binding<T> extends Into<Binding<T>> {
    record Const<T>(T value) implements Binding<T> {}
    record Reactive<T>(RSignal<T> signal) implements Binding<T> {}

    static <T> Binding<T> of(RSignal<T> value) {
        return new Reactive<>(value);
    }

    static <T> Binding<T> of(T value) {
        return new Const<>(value);
    }

    default T snapshot() {
        return switch (this) {
            case Binding.Const<T> v -> v.value;
            case Binding.Reactive<T> v -> v.signal.get();
        };
    }

    default boolean isReactive() {
        return this instanceof Binding.Reactive<T>;
    }

    @Override
    default Binding<T> into() {
        return this;
    }
}
