package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.utils.Utils;

import java.io.IOException;

public class Lower implements AssetFunction {
    @Override
    public Signature getSignature() {
        return new Signature("lower", Utils.arr(StringType.I), StringType.I);
    }

    @Override
    public TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException {
        StringType.Value s = (StringType.Value) arguments[0];
        return new StringType.Value(cursorState, s.value().toLowerCase());
    }
}
