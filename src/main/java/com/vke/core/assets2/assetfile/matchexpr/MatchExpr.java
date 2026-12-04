package com.vke.core.assets2.assetfile.matchexpr;

import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;

public interface MatchExpr {
    boolean matches(AssetCandCtx ctx, SegmentedPath candidate) throws IOException;
}
