package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.types.IntType;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.utils.Utils;

import java.io.IOException;
import java.util.Objects;

public class Eq implements AssetFunction {
    @Override
    public Signature getSignature() {
        return new Signature("eq", Utils.arr(StringType.I, StringType.I), IntType.I);
    }

    @Override
    public TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException {
        StringType.Value left = (StringType.Value) arguments[0];
        StringType.Value right = (StringType.Value) arguments[1];
        if (Objects.equals(left.value(), right.value())) {
            return new IntType.Value(cursorState, 1);
        }
        return new IntType.Value(cursorState, 0);
    }
}
