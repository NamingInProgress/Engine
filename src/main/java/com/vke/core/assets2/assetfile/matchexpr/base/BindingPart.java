package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.io.SegmentedPath;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.nio.file.Path;

public class BindingPart extends CurrentlikePart{
    private final String bindingName;
    private final SourceCursor.State state;

    public BindingPart(String bindingName, SourceCursor.State state, boolean isDirMode) {
        super(isDirMode);
        this.bindingName = bindingName;
        this.state = state;
    }

    @Override
    public boolean matches(AssetCandCtx ctx, SegmentedPath path) throws IOException {
        if (path.isEmpty()) return false;
        Path binding = ctx.bindings().get(bindingName);
        if (binding == null) {
            String msg = state.createExceptionMessage("Cannot find binding '~" + bindingName + "'");
            throw new IOException(msg);
        }
        SegmentedPath bindingPath = intoSegmentPath(ctx.root(), binding);
        return matchFromAnchor(ctx, bindingPath, path);
    }

    @Override
    protected String getPartRepr() {
        return "~" + bindingName;
    }

    @Override
    public SegmentedPath resolveSelf(AssetCandCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        Path binding = ctx.bindings().get(bindingName);
        if (binding == null) {
            String msg = cursorState.createExceptionMessage("Cannot find binding '~" + bindingName + "'");
            throw new IOException(msg);
        }
        return intoSegmentPath(ctx.root(), binding);
    }
}
