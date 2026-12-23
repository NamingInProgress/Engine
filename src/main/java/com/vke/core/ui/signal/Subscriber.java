package com.vke.core.ui.signal;

public interface Subscriber<T> {
    void onValueChanged(T oldValue, T newValue);
}
