package com.vke.core.assets2.assetfile.matchexpr.base;

import com.vke.utils.io.SegmentedPath;

import java.nio.file.Files;
import java.nio.file.Path;

public abstract class CurrentlikePart extends BasePart {
    protected final boolean isDirMode;

    protected SegmentedPath intoSegmentPath(Path curr) {
        if (isDirMode) {
            if (!Files.isDirectory(curr)) {
                curr = curr.getParent();
                if (curr == null) {
                    return null;
                }
            }
        }
        return SegmentedPath.ofPath(curr);
    }

    protected CurrentlikePart(boolean isDirMode) {
        this.isDirMode = isDirMode;
    }
}
