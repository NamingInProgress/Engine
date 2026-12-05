package com.vke.core.assets2.assetfile.function.types;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.utils.iter.helpers.option.Option;

public class FloatType implements ValueType {
    public static FloatType I = new FloatType();

    @Override
    public String getName() {
        return "float";
    }

    @Override
    public boolean canConvertFrom(ValueType target) {
        return target.isAnyOf(IntType.I, StringType.I);
    }

    @Override
    public Option<TypedValue> tryConvertFrom(TypedValue value) {
        Float i = switch (value) {
            case IntType.Value(_, int val) -> (float) val;
            case StringType.Value(_, String val) -> Option.useIfNotFaulty(() -> Float.parseFloat(val)).unwrapOrNull();
            default -> null;
        };
        return Option.useIfNotNull(i).map(f -> new Value(value.getCursorState(), f));
    }

    public record Value(SourceCursor.State cursorState, float value) implements TypedValue {
        @Override
        public ValueType getType() {
            return FloatType.I;
        }

        @Override
        public SourceCursor.State getCursorState() {
            return cursorState;
        }
    }
}
