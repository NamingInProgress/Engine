package com.vke.core.asset2.assetfile.block;

public sealed interface BlockStmt {
    record NamedValue(String name, Value value) implements BlockStmt {}
    record ApplyTemplate(String name, Block arguments) implements BlockStmt {}
    record MatchForPath(MatchExprBlock matchExprBlock) implements BlockStmt {}
}
