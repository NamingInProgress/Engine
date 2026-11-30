package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.matchexpr.MatchCtx;
import com.vke.utils.io.SegmentedPath;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

public class ParentPart extends BasePart {
    @Override
    public boolean matches(MatchCtx ctx, SegmentedPath path) throws IOException {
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
    public SegmentedPath resolve(MatchCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        requirePathNotNull(path, cursorState);
        return path.removeLast();
    }
}
