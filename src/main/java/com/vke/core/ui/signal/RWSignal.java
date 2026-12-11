package com.vke.core.ui.signal;

public interface RWSignal<T> extends RSignal<T> {
    void set(T value);
}
