package com.vke.core.assets2.assetfile.block;

import com.vke.api.parsing.SourceCursor;

public sealed interface Value permits Block, StringValue, FnCallValue, PathExprValue {
    SourceCursor.State getCursorState();
}
