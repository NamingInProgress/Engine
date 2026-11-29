package com.vke.core.asset2.assetfile.matchexpr;

import com.vke.utils.io.SegmentedPath;

import java.io.IOException;
import java.nio.file.Path;

public interface MatchExpr {
    boolean matches(MatchCtx ctx, SegmentedPath candidate) throws IOException;
}
