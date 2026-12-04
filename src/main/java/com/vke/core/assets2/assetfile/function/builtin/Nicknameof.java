package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.types.PathExprType;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.core.assets2.assetfile.matchexpr.BaseExpr;
import com.vke.utils.Utils;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;

public class Nicknameof implements AssetFunction {
    @Override
    public Signature getSignature() {
        return new Signature("nicknameof", Utils.arr(PathExprType.I), StringType.I);
    }

    @Override
    public TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException {
        PathExprType.Value path = (PathExprType.Value) arguments[0];
        BaseExpr expr = path.value();
        SegmentedPath resolved = expr.resolve(ctx);
        String asString = resolved.last();
        if (asString == null) {
            return new StringType.Value(cursorState, "");
        }
        int lastDot = asString.lastIndexOf('.');
        if (lastDot == -1) return new StringType.Value(path.getCursorState(), asString);
        return new StringType.Value(cursorState, asString.substring(0, lastDot));
    }
}
