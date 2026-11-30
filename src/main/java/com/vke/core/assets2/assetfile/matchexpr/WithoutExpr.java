package com.vke.core.assets2.assetfile.matchexpr;

import java.nio.file.Path;

public class WithoutExpr implements MatchExpr {
    private final MatchExpr whole;
    private final MatchExpr sub;

    public WithoutExpr(MatchExpr whole, MatchExpr sub) {
        this.whole = whole;
        this.sub = sub;
    }

    @Override
    public boolean matches(MatchCtx ctx, Path candidate) {
        return whole.matches(ctx, candidate) && !sub.matches(ctx, candidate);
    }
}
