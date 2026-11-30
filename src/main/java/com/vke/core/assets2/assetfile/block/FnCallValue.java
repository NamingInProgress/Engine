package com.vke.core.assets2.assetfile.block;

import com.vke.api.parsing.SourceCursor;

import java.util.List;

public non-sealed class FnCallValue implements Value {
    private final SourceCursor.State cursorState;
    private final String fnName;
    private final List<Value> arguments;

    public FnCallValue(SourceCursor.State cursorState, String fnName, List<Value> arguments) {
        this.cursorState = cursorState;
        this.fnName = fnName;
        this.arguments = arguments;
    }

    public String getFnName() {
        return fnName;
    }

    public List<Value> getArguments() {
        return arguments;
    }

    @Override
    public SourceCursor.State getCursorState() {
        return cursorState;
    }
}
