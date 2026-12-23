package com.vke.core.ui.vdom;

import java.util.function.Consumer;

public interface Binder {
    <T> void bind(Prop<T> prop, Consumer<T> cons);
    void unbind(Prop<?> prop);
}
