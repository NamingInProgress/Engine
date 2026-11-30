package com.vke.core.assets2.assetfile.block;

import com.vke.api.parsing.SourceCursor;

public non-sealed class StringValue implements Value {
    private final SourceCursor.State cursorState;
    private final String string;

    public StringValue(SourceCursor.State cursorState, String string) {
        this.cursorState = cursorState;
        this.string = string;
    }

    public String string() {
        return string;
    }

    @Override
    public SourceCursor.State getCursorState() {
        return cursorState;
    }
}
