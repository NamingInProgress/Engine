package com.vke.utils.types;

/// DRY code principles compliant code (but only for an event) (not anymore, fixed on 9.12.2026 at 17:36:10)
public class AbstractSingleValueGetterSetterClass<T> {
    private T value;

    public void setSingleValue(T newValue) {
        this.value = newValue;
    }

    public T getSingleValue() {
        return value;
    }
}
