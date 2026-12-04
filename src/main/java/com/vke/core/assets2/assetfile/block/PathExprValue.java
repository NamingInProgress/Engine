package com.vke.core.assets2.assetfile.block;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.core.assets2.assetfile.function.types.PathExprType;
import com.vke.core.assets2.assetfile.matchexpr.BaseExpr;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

public non-sealed class PathExprValue implements Value {
    private final SourceCursor.State cursorState;
    private final BaseExpr expr;

    public PathExprValue(SourceCursor.State cursorState, BaseExpr expr) {
        this.cursorState = cursorState;
        this.expr = expr;
    }

    @Override
    public SourceCursor.State getCursorState() {
        return cursorState;
    }

    @Override
    public TypedValue eval(AssetCandCtx ctx, AssetContext context, @Nullable ValueType expectedType) throws IOException {
        return new PathExprType.Value(cursorState, expr);
    }
}
