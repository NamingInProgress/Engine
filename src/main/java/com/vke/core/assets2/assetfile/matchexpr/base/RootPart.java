package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.io.SegmentedPath;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

public class RootPart extends BasePart {
    @Override
    public boolean matches(AssetCandCtx ctx, SegmentedPath path) throws IOException {
        SegmentedPath root = SegmentedPath.ofPath(ctx.root());
        if (next != null) {
            return next.matches(ctx, path);
        }
        return path.equals(root);
    }

    @Override
    protected String getPartRepr() {
        return "/";
    }

    @Override
    public SegmentedPath resolveSelf(AssetCandCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        return SegmentedPath.ofPath(ctx.root());
    }
}
