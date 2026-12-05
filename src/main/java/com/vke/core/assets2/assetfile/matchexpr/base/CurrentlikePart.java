package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.core.assets2.AssetCandCtx;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public abstract class CurrentlikePart extends BasePart {
    protected final boolean isDirMode;

    protected SegmentedPath intoSegmentPath(Path root, Path curr) {
        //curr is relative to the bundle, so the filesystem check needs the root
        if (isDirMode && !Files.isDirectory(root.resolve(curr))) {
            curr = curr.getParent();
            if (curr == null) {
                return new SegmentedPath(new String[0], "/");
            }
        }
        return SegmentedPath.ofPath(curr);
    }

    protected boolean matchFromAnchor(AssetCandCtx ctx, SegmentedPath anchor, SegmentedPath path) throws IOException {
        BasePart rest = next;
        //leading '..' parts move the anchor, so they must be applied before stripping it
        while (rest instanceof ParentPart) {
            if (anchor.isEmpty()) return false;
            anchor = anchor.removeLast();
            rest = rest.next;
        }
        SegmentedPath relative = anchor.relativeTo(path);
        if (relative == null) return false;
        if (rest != null) {
            return rest.matches(ctx, relative);
        }
        return relative.isEmpty();
    }

    protected CurrentlikePart(boolean isDirMode) {
        this.isDirMode = isDirMode;
    }
}
