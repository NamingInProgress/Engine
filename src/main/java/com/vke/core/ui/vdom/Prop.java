package com.vke.core.ui.vdom;

import com.vke.core.ui.signal.RSignal;

public class Prop<T> {
    public static final int VISUAL = 1;
    public static final int LAYOUT = 2;

    private final String name;
    private final int invalidates;

    public Prop(String name, int invalidates) {
        this.name = name;
        this.invalidates = invalidates;
    }

    public PropMod set(T value) {
        return new PropMod.Setter<>(this, new Binding.Const<>(value));
    }

    public PropMod set(RSignal<T> value) {
        return new PropMod.Setter<>(this, new Binding.Reactive<>(value));
    }

    public PropMod set(Binding<T> value) {
        return new PropMod.Setter<>(this, value);
    }
}
