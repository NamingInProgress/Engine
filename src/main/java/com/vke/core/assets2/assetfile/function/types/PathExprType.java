package com.vke.core.assets2.assetfile.function.types;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.core.assets2.assetfile.matchexpr.BaseExpr;
import com.vke.utils.iter.helpers.option.Option;

public class PathExprType implements ValueType {
    public static PathExprType I = new PathExprType();

    @Override
    public String getName() {
        return "pathexpr";
    }

    @Override
    public boolean canConvertFrom(ValueType target) {
        return false;
    }

    @Override
    public Option<TypedValue> tryConvertFrom(TypedValue value) {
        return Option.none();
    }

    public record Value(SourceCursor.State cursorState, BaseExpr value) implements TypedValue {
        @Override
        public ValueType getType() {
            return PathExprType.I;
        }

        @Override
        public SourceCursor.State getCursorState() {
            return cursorState;
        }
    }
}
