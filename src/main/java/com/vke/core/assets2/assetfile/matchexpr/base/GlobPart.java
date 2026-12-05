package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.StringUtils;
import com.vke.utils.io.SegmentedPath;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

public class GlobPart extends BasePart {
    private final String[] pattern;

    public GlobPart(String[] pattern) {
        this.pattern = pattern;
    }

    @Override
    public boolean matches(AssetCandCtx ctx, SegmentedPath path) throws IOException {
        if (path.isEmpty()) return false;
        String currentName = path.first();
        if (StringUtils.glob(pattern, currentName)) {
            if (next != null) {
                SegmentedPath nextPath = path.fromIndex(1);
                return next.matches(ctx, nextPath);
            }
            return path.length() == 1;
        }
        return false;
    }

    @Override
    protected String getPartRepr() {
        if (pattern.length == 0) {
            return "#GLOB_PART";
        }
        return pattern[0];
    }

    @Override
    public SegmentedPath resolveSelf(AssetCandCtx ctx, @Nullable SegmentedPath path, SourceCursor.State cursorState) throws IOException {
        if (pattern.length != 1) {
            String error = cursorState.createExceptionMessage("path expressions have to resolve down to a single, definite node, this means that a glob part cannot have wildcards in it.");
            throw new IOException(error);
        }
        requirePathNotNull(path, cursorState);
        return path.extend(pattern[0]);
    }
}
