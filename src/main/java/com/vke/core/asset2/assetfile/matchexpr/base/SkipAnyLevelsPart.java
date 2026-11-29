package com.vke.core.asset2.assetfile.matchexpr.base;

import com.vke.core.asset2.assetfile.matchexpr.MatchCtx;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;
import java.nio.file.Path;

public class SkipAnyLevelsPart extends BasePart {
    @Override
    public boolean matches(MatchCtx ctx, SegmentedPath path) throws IOException {
        if (next == null) return false;
        SegmentedPath current = path;
        while (!current.isEmpty()) {
            if (next.matches(ctx, current)) {
                return true;
            }
            current = current.fromIndex(1);
        }
        return false;
    }

    @Override
    protected String getPartRepr() {
        return "**";
    }
}
