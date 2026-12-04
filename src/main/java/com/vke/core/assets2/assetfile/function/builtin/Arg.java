package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Block;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.utils.Utils;

import java.io.IOException;

public class Arg implements AssetFunction {
    @Override
    public Signature getSignature() {
        return new Signature("arg", Utils.arr(StringType.I), null);
    }

    @Override
    public TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException {
        StringType.Value nameValue = (StringType.Value) arguments[0];
        String argName = nameValue.value();
        Block args = ctx.getArgs();
        if (args == null) {
            //no cursor state here :/
            String info = "";
            Identifier assetName = ctx.getAssetName();
            if (assetName != null) {
                info = " (the error happened on the asset " + assetName + ")";
            }
            throw new IOException("Internal error -> args is null -> contact vke team ASAP" + info);
        }
        Value value = args.tryFindValue(argName);
        if (value == null) {
            String error = args.getCursorState().createExceptionMessage("Expected arg '" + argName + "'!");
            throw new IOException(error);
        }
        return value.eval(ctx, context, null);
    }
}
