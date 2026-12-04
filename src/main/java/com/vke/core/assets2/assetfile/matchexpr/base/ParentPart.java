package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.io.SegmentedPath;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

public class ParentPart extends BasePart {
    @Override
    public boolean matches(AssetCandCtx ctx, SegmentedPath path) throws IOException {
        if (path.isEmpty()) return false;
        if (next != null) {
            return next.matches(ctx, path.removeLast());
        }
        return false;
    }

    @Override
    protected String getPartRepr() {
        return "..";
    }

    @Override
    public SegmentedPath resolveSelf(AssetCandCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        requirePathNotNull(path, cursorState);
        return path.removeLast();
    }
}
