package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.Assets;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.core.assets2.assetfile.function.types.VoidType;
import com.vke.utils.Utils;

import java.io.IOException;

public class LogS_V implements AssetFunction {
    @Override
    public Signature getSignature() {
        return new Signature("log", Utils.arr(StringType.I), VoidType.I);
    }

    @Override
    public TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException {
        StringType.Value logValue = (StringType.Value) arguments[0];
        Assets.LOGGER.debug(logValue.value());
        return new VoidType.Value(cursorState);
    }
}
