package com.vke.core.assets2.assetfile.matchexpr;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.assetfile.matchexpr.base.BasePart;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;

public class BaseExpr implements MatchExpr {
    private final BasePart first;
    private final SourceCursor.State cursorState;

    public BaseExpr(BasePart first, SourceCursor.State cursorState) {
        this.first = first;
        this.cursorState = cursorState;
    }

    @Override
    public boolean matches(AssetCandCtx ctx, SegmentedPath candidate) throws IOException {
        return first.matches(ctx, candidate);
    }

    public SegmentedPath resolve(AssetCandCtx ctx) throws IOException {
        return first.resolve(ctx, null, cursorState);
    }
}
