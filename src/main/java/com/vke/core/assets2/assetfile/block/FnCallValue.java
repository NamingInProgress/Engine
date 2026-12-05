package com.vke.core.assets2.assetfile.block;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.ValueType;
import com.vke.utils.iter.helpers.option.Option;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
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

    @Override
    public TypedValue eval(AssetCandCtx ctx, AssetContext context, @Nullable ValueType expectedType) throws IOException {
        TypedValue[] args = new TypedValue[arguments.size()];
        ValueType[] argTypes = new ValueType[arguments.size()];
        for (int i = 0; i < argTypes.length; i++) {
            TypedValue argValue = arguments.get(i).eval(ctx, context, null);
            args[i] = argValue;
            argTypes[i] = argValue.getType();
        }
        AssetFunction.Signature sig = new AssetFunction.Signature(fnName, argTypes, expectedType);
        Option<AssetFunction> fnOpt = context.getAssetFunctions().findOptimalFunction(sig);
        if (fnOpt.isNone()) {
            String error = cursorState.createExceptionMessage("No overload found for " + sig + "!");
            throw new IOException(error);
        }
        AssetFunction fn = fnOpt.unwrap();
        AssetFunction.Signature actualSig = fn.getSignature();
        ValueType[] actualArgTypes = actualSig.argTypes();
        for (int i = 0; i < args.length; i++) {
            TypedValue arg = args[i];
            ValueType argType = arg.getType();
            ValueType actualType = actualArgTypes[i];
            if (!argType.nameEq(actualType)) {
                //this should convert always
                TypedValue converted = actualType.tryConvertFrom(arg).expect("signature handles this");
                args[i] = converted;
            }
        }
        return fn.invoke(ctx, context, args, getCursorState());
    }
}
