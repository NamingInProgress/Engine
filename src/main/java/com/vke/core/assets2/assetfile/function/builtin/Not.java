package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.types.IntType;
import com.vke.utils.Utils;

import java.io.IOException;

public class Not implements AssetFunction {
    @Override
    public Signature getSignature() {
        return new Signature("not", Utils.arr(IntType.I), IntType.I);
    }

    @Override
    public TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException {
        IntType.Value val = (IntType.Value) arguments[0];
        return new IntType.Value(cursorState, 1 - val.value());
    }
}
