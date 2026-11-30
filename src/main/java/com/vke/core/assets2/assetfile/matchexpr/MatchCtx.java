package com.vke.core.assets2.assetfile.matchexpr;

import java.nio.file.Path;
import java.util.Map;

public record MatchCtx(Path root, Path ctxNode, Map<String, Path> bindings) {}
