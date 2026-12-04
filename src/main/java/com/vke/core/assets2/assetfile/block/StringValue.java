package com.vke.core.assets2.assetfile.block;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.core.assets2.assetfile.function.types.StringType;
import org.jetbrains.annotations.Nullable;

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

    @Override
    public TypedValue eval(AssetCandCtx ctx, AssetContext context, @Nullable ValueType expectedType) {
        return new StringType.Value(cursorState, string);
    }
}
