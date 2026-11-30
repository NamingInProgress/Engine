package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.core.assets2.assetfile.matchexpr.MatchCtx;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;

public class SkipAtLeastOneLevelsPart extends BasePart {
    @Override
    public boolean matches(MatchCtx ctx, SegmentedPath path) throws IOException {
        if (next == null) return false;
        SegmentedPath current = path;
        while (!current.isEmpty()) {
            current = current.fromIndex(1);
            if (next.matches(ctx, current)) {
                return true;
            }
        }
        return false;
    }

    @Override
    protected String getPartRepr() {
        return "++";
    }
}
