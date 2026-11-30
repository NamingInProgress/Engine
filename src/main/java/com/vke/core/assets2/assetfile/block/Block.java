package com.vke.core.assets2.assetfile.block;

import com.vke.api.parsing.SourceCursor;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public non-sealed class Block implements Value {
    private final List<BlockStmt> stmts;
    private final SourceCursor.State cursorState;
    private final String contextName;

    public Block(SourceCursor.State cursorState, String contextName) {
        this.cursorState = cursorState;
        this.contextName = contextName;
        this.stmts = new ArrayList<>();
    }

    public void addStmt(BlockStmt stmt) {
        stmts.add(stmt);
    }

    public Value tryFindValue(String name) {
        for (BlockStmt stmt : stmts) {
            if (stmt instanceof BlockStmt.NamedValue(String valName, Value value)) {
                if (Objects.equals(name, valName)) {
                    return value;
                }
            }
        }
        return null;
    }

    public Value expectValue(String name) throws IOException {
        Value val = tryFindValue(name);
        if (val != null) return val;
        String ctx = contextName == null ? "" : " in block '" + contextName + "'";
        String error = String.format("Missing value '%s'%s", name, ctx);
        throw new IOException(cursorState.createExceptionMessage(error));
    }

    @Override
    public SourceCursor.State getCursorState() {
        return cursorState;
    }
}
