package com.vke.core.assets2.assetfile.block;

import com.vke.core.assets2.assetfile.matchexpr.MatchExpr;
import org.jetbrains.annotations.Nullable;

public class MatchExprBlock {
    private final MatchExpr matchExpr;
    private final @Nullable String binding;
    private final Block block;

    public MatchExprBlock(MatchExpr matchExpr, Block block) {
        this(matchExpr, null, block);
    }

    public MatchExprBlock(MatchExpr matchExpr, @Nullable String binding, Block block) {
        this.matchExpr = matchExpr;
        this.binding = binding;
        this.block = block;
    }

    public Block getBlock() {
        return block;
    }

    public MatchExpr getMatchExpr() {
        return matchExpr;
    }

    public @Nullable String getBinding() {
        return binding;
    }

    public boolean hasBinding() {
        return binding != null;
    }
}
