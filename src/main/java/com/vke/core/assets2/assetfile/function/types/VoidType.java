package com.vke.core.assets2.assetfile.function.types;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.utils.iter.helpers.option.Option;

public class VoidType implements ValueType {
    public static VoidType I = new VoidType();

    @Override
    public String getName() {
        return "void";
    }

    @Override
    public boolean canConvertFrom(ValueType target) {
        return true;
    }

    @Override
    public Option<TypedValue> tryConvertFrom(TypedValue value) {
        return Option.some(new Value(value.getCursorState()));
    }

    public record Value(SourceCursor.State cursorState) implements TypedValue {
        @Override
        public ValueType getType() {
            return VoidType.I;
        }

        @Override
        public SourceCursor.State getCursorState() {
            return cursorState;
        }
    }
}
