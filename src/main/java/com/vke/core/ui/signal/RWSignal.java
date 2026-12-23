package com.vke.core.ui.signal;

public interface RWSignal<T> extends RSignal<T> {
    /**
     * Sets the signal to the given value and notifies any subscriptions
     * @param value
     */
    void set(T value);
}
