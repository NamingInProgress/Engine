package com.vke.core.asset2.assetfile.block;

import com.vke.api.parsing.SourceCursor;

public sealed interface Value permits Block, StringValue, FnCallValue, PathExprValue {
    SourceCursor.State getCursorState();
}
