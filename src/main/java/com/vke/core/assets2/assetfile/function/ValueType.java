package com.vke.core.assets2.assetfile.function;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.utils.iter.helpers.Option;

import java.io.IOException;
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

    default Option<TypedValue> tryConvert(ValueType target, TypedValue value) {
        return tryConvertFrom(value).orElse(() -> tryConvertTo(target, value));
    }

    default boolean nameEq(ValueType other) {
        return Objects.equals(getName(), other.getName());
    }

    default boolean isAnyOf(ValueType... ts) {
        for (ValueType t : ts) {
            if (t.nameEq(this)) {
                return true;
            }
        }
        return false;
    }

    @SuppressWarnings("unchecked")
    default <V> V convertFromValue(com.vke.core.assets2.assetfile.block.Value value, AssetCandCtx ctx, AssetContext context) throws IOException {
        TypedValue typedVal = value.eval(ctx, context, null);
        ValueType type = typedVal.getType();
        if (type.nameEq(this)) {
            return (V) typedVal;
        }
        Option<TypedValue> converted = type.tryConvert(this, typedVal);
        if (converted.isNone()) {
            SourceCursor.State state = value.getCursorState();
            throw new IOException(state.createExceptionMessage("Cannot convert value to " + getName()));
        }
        return (V) converted.unwrap();
    }
}
