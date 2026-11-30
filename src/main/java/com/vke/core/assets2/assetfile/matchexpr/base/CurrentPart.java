package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.matchexpr.MatchCtx;
import com.vke.utils.io.SegmentedPath;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;

public class CurrentPart extends CurrentlikePart {
    public CurrentPart(boolean isDirMode) {
        super(isDirMode);
    }

    @Override
    public boolean matches(MatchCtx ctx, SegmentedPath path) throws IOException {
        if (path.isEmpty()) return false;
        Path curr = ctx.ctxNode();
        SegmentedPath current = intoSegmentPath(curr);
        if (current == null) return false;
        SegmentedPath relative = current.relativeTo(path);
        if (relative == null) {
            return false;
        }
        if (next != null) {
            return next.matches(ctx, relative);
        }
        return relative.isEmpty();
    }

    @Override
    protected String getPartRepr() {
        return "~";
    }

    @Override
    public SegmentedPath resolve(MatchCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        Path curr = ctx.ctxNode();
        SegmentedPath current = intoSegmentPath(curr);
        if (current == null) {
            String msg = cursorState.createExceptionMessage("This file does not have a parent directory somehow lol");
            throw new IOException(msg);
        }
        return current;
    }
}
