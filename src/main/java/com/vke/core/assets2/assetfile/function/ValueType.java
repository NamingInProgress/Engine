package com.vke.core.assets2.assetfile.function;

import com.vke.utils.iter.helpers.Option;

import java.util.Objects;

public interface ValueType {
    String getName();
    boolean canConvertFrom(ValueType source);
    default boolean canConvertTo(ValueType target) {
        return target.canConvertFrom(this);
    }

    Option<TypedValue> tryConvertFrom(TypedValue value);

    default Option<TypedValue> tryConvertTo(ValueType target, TypedValue value) {
        return Option.none();
    }

    default Option<TypedValue> tryConvertFrom2(TypedValue value) {
        return tryConvertFrom(value).orElse(() -> tryConvertTo())
    }

    default boolean nameEq(ValueType other) {
        return Objects.equals(getName(), other.getName());
    }
}
