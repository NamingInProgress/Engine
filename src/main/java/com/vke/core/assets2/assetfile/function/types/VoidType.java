package com.vke.core.assets2.assetfile.function.types;

import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.utils.iter.helpers.Option;

public class VoidType implements ValueType {
    public static VoidType INSTANCE = new VoidType();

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
        return Option.some(new Value());
    }

    public static class Value implements TypedValue {
        @Override
        public ValueType getType() {
            return VoidType.INSTANCE;
        }
    }
}
