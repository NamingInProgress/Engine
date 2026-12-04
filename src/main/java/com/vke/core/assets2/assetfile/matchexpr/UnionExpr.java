package com.vke.core.assets2.assetfile.matchexpr;

import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;
import java.nio.file.Path;

public class UnionExpr implements MatchExpr {
    private final MatchExpr left;
    private final MatchExpr right;

    public UnionExpr(MatchExpr left, MatchExpr right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean matches(AssetCandCtx ctx, SegmentedPath candidate) throws IOException {
        return left.matches(ctx, candidate) || right.matches(ctx, candidate);
    }
}
