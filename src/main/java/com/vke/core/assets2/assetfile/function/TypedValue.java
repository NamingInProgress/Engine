package com.vke.core.assets2.assetfile.function;

import com.vke.api.parsing.SourceCursor;

public interface TypedValue {
    ValueType getType();
    SourceCursor.State getCursorState();
}
