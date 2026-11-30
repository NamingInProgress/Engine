package com.vke.core.assets2.assetfile.matchexpr;

import com.vke.utils.io.SegmentedPath;

import java.io.IOException;

public interface MatchExpr {
    boolean matches(MatchCtx ctx, SegmentedPath candidate) throws IOException;
}
