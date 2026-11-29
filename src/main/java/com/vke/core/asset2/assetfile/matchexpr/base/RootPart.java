package com.vke.core.asset2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.asset2.assetfile.matchexpr.MatchCtx;
import com.vke.utils.io.SegmentedPath;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;

public class RootPart extends BasePart {
    @Override
    public boolean matches(MatchCtx ctx, SegmentedPath path) throws IOException {
        SegmentedPath root = SegmentedPath.ofPath(ctx.root());
        if (next != null) {
            return next.matches(ctx, root);
        }
        return path.equals(root);
    }

    @Override
    protected String getPartRepr() {
        return "/";
    }

    @Override
    public SegmentedPath resolve(MatchCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        return SegmentedPath.ofPath(ctx.root());
    }
}
