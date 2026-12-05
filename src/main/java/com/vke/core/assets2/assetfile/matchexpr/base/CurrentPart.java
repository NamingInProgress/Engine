package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.io.SegmentedPath;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;

public class CurrentPart extends CurrentlikePart {
    public CurrentPart(boolean isDirMode) {
        super(isDirMode);
    }

    @Override
    public boolean matches(AssetCandCtx ctx, SegmentedPath path) throws IOException {
        if (path.isEmpty()) return false;
        Path curr = ctx.ctxNode();
        SegmentedPath current = intoSegmentPath(ctx.root(), curr);
        return matchFromAnchor(ctx, current, path);
    }

    @Override
    protected String getPartRepr() {
        return "~";
    }

    @Override
    public SegmentedPath resolveSelf(AssetCandCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        Path curr = ctx.ctxNode();
        return intoSegmentPath(ctx.root(), curr);
    }
}
