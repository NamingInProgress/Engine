package com.vke.core.assets2.assetfile.function.types;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.block.Block;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.utils.iter.helpers.option.Option;

public class BLockType implements ValueType {
    public static BLockType I = new BLockType();

    @Override
    public String getName() {
        return "block";
    }

    @Override
    public boolean canConvertFrom(ValueType target) {
        return false;
    }

    @Override
    public Option<TypedValue> tryConvertFrom(TypedValue value) {
        return Option.none();
    }

    public record Value(Block block) implements TypedValue {
        @Override
        public ValueType getType() {
            return BLockType.I;
        }

        @Override
        public SourceCursor.State getCursorState() {
            return block.getCursorState();
        }
    }
}
