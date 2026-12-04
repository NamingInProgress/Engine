package com.vke.core.assets2.assetfile.function.types;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.utils.Utils;
import com.vke.utils.iter.helpers.Option;

public class IntType implements ValueType {
    public static IntType I = new IntType();

    @Override
    public String getName() {
        return "int";
    }

    @Override
    public boolean canConvertFrom(ValueType target) {
        return target.isAnyOf(FloatType.I, StringType.I);
    }

    @Override
    public Option<TypedValue> tryConvertFrom(TypedValue value) {
        Integer i = switch (value) {
            case FloatType.Value(_, float val) -> (int) val;
            case StringType.Value(_, String val) -> Option.useIfNotFaulty(() -> Integer.parseInt(val)).unwrapOrNull();
            default -> null;
        };
        return Option.useIfNotNull(i).map(v -> new Value(value.getCursorState(), v));
    }

    public record Value(SourceCursor.State cursorState, int value) implements TypedValue {
        @Override
        public ValueType getType() {
            return IntType.I;
        }

        @Override
        public SourceCursor.State getCursorState() {
            return cursorState;
        }
    }
}
