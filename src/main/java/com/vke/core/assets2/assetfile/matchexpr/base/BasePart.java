package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.io.SegmentedPath;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

public abstract class BasePart {
    protected BasePart next;

    public abstract boolean matches(AssetCandCtx ctx, SegmentedPath path) throws IOException;

    public void setLast(BasePart last) {
        if (next != null) {
            next.setLast(last);
            return;
        }
        this.next = last;
    }

    protected abstract String getPartRepr();

    protected SegmentedPath resolveSelf(AssetCandCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        String error = cursorState.createExceptionMessage("The part '" + getPartRepr() + "' cannot be used as a path expression; they have to resolve to a single defined node.");
        throw new IOException(error);
    }

    public SegmentedPath resolve(AssetCandCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        SegmentedPath thisPath = resolveSelf(ctx, path, cursorState);
        if (next != null) {
            thisPath = next.resolve(ctx, thisPath, cursorState);
        }
        return thisPath;
    }

    @Contract("null, _ -> fail")
    protected void requirePathNotNull(@Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        if (path == null) {
            //should in theory not happen
            String error = cursorState.createExceptionMessage("Incoming path of '" + getPartRepr() + "' must be non-null!");
            throw new IOException(error);
        }
    }
}
