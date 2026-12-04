package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Block;
import com.vke.core.assets2.assetfile.block.BlockStmt;
import com.vke.core.assets2.assetfile.block.StringValue;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.types.BLockType;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.utils.Utils;

import java.io.IOException;

public class Decode implements AssetFunction {
    @Override
    public Signature getSignature() {
        return new Signature("decode", Utils.arr(StringType.I, StringType.I), BLockType.I);
    }

    @Override
    public TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException {
        StringType.Value decoderVal = (StringType.Value) arguments[0];
        StringType.Value targetVal = (StringType.Value) arguments[1];
        Block result = new Block(cursorState, "<decode-generated>");
        result.addStmt(new BlockStmt.NamedValue("decoder", new StringValue(decoderVal.getCursorState(), decoderVal.value())));
        result.addStmt(new BlockStmt.NamedValue("target", new StringValue(targetVal.getCursorState(), targetVal.value())));
        return new BLockType.Value(result);
    }
}
