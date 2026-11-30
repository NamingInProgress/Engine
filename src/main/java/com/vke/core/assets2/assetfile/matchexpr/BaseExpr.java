package com.vke.core.assets2.assetfile.matchexpr;

import com.vke.core.assets2.assetfile.matchexpr.base.BasePart;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;

public class BaseExpr implements MatchExpr {
    private final BasePart first;

    public BaseExpr(BasePart first) {
        this.first = first;
    }

    @Override
    public boolean matches(MatchCtx ctx, SegmentedPath candidate) throws IOException {
        return first.matches(ctx, candidate);
    }
}
