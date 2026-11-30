package com.vke.core.assets2.assetfile.matchexpr;

import java.nio.file.Path;

public class UnionExpr implements MatchExpr {
    private final MatchExpr left;
    private final MatchExpr right;

    public UnionExpr(MatchExpr left, MatchExpr right) {
        this.left = left;
        this.right = right;
    }

    @Override
    public boolean matches(MatchCtx ctx, Path candidate) {
        return left.matches(ctx, candidate) || right.matches(ctx, candidate);
    }
}
