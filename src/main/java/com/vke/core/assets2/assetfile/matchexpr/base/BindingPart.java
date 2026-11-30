package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.assetfile.matchexpr.MatchCtx;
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
    public boolean matches(MatchCtx ctx, SegmentedPath path) throws IOException {
        if (path.isEmpty()) return false;
        Path binding = ctx.bindings().get(bindingName);
        if (binding == null) {
            String msg = state.createExceptionMessage("Cannot find binding '~" + bindingName + "'");
            throw new IOException(msg);
        }
        SegmentedPath bindingPath = intoSegmentPath(binding);
        if (bindingPath == null) return false;
        SegmentedPath relative = bindingPath.relativeTo(path);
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
        return "~" + bindingName;
    }

    @Override
    public SegmentedPath resolve(MatchCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        Path binding = ctx.bindings().get(bindingName);
        if (binding == null) {
            String msg = cursorState.createExceptionMessage("Cannot find binding '~" + bindingName + "'");
            throw new IOException(msg);
        }
        SegmentedPath bindingPath = intoSegmentPath(binding);
        if (bindingPath == null) {
            String msg = cursorState.createExceptionMessage("This file does not have a parent directory somehow lol");
            throw new IOException(msg);
        }
        return bindingPath;
    }
}
