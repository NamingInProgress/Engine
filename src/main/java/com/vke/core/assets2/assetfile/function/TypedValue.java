package com.vke.core.assets2.assetfile.function;

import com.vke.utils.iter.helpers.Option;

public interface TypedValue {
    ValueType getType();

    default Option<TypedValue> tryConvertInto(ValueType type) {
        return type.tryConvertFrom(this);
    }
}
