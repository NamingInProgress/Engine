package com.vke.core.assets2.assetfile.matchexpr;

import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;
import java.nio.file.Path;

public class WithoutExpr implements MatchExpr {
    private final MatchExpr whole;
    private final MatchExpr sub;

    public WithoutExpr(MatchExpr whole, MatchExpr sub) {
        this.whole = whole;
        this.sub = sub;
    }

    @Override
    public boolean matches(AssetCandCtx ctx, SegmentedPath candidate) throws IOException {
        return whole.matches(ctx, candidate) && !sub.matches(ctx, candidate);
    }
}
