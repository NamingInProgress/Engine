package com.vke.core.assets2.assetfile.block;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;

public sealed interface Value permits Block, StringValue, FnCallValue, PathExprValue {
    SourceCursor.State getCursorState();

    TypedValue eval(AssetCandCtx ctx, AssetContext context, @Nullable ValueType expectedType) throws IOException;
}
