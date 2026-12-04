package com.vke.core.assets2.assetfile.function.types;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.utils.iter.helpers.Option;

import java.io.IOException;

public class StringType implements ValueType {
    public static StringType I = new StringType();

    @Override
    public String getName() {
        return "string";
    }

    @Override
    public boolean canConvertFrom(ValueType target) {
        return target.isAnyOf(IntType.I, FloatType.I);
    }

    @Override
    public Option<TypedValue> tryConvertFrom(TypedValue value) {
        String i = switch (value) {
            case IntType.Value(_, int val) -> Integer.toString(val);
            case FloatType.Value(_, float val) -> Float.toString(val);
            default -> null;
        };
        return Option.useIfNotNull(i).map(v -> new Value(value.getCursorState(), v));
    }

    public record Value(SourceCursor.State cursorState, String value) implements TypedValue {
        @Override
        public ValueType getType() {
            return StringType.I;
        }

        @Override
        public SourceCursor.State getCursorState() {
            return cursorState;
        }
    }
}
