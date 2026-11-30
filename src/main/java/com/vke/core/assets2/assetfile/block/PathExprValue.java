package com.vke.core.assets2.assetfile.block;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.matchexpr.BaseExpr;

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
}
