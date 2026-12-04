package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.api.logger.LogLevel;
import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.Assets;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.core.assets2.assetfile.function.types.VoidType;
import com.vke.utils.StringUtils;
import com.vke.utils.Utils;

import java.io.IOException;

public class LogSS_V implements AssetFunction {
    @Override
    public AssetFunction.Signature getSignature() {
        return new AssetFunction.Signature("log", Utils.arr(StringType.I, StringType.I), VoidType.I);
    }

    @Override
    public TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException {
        StringType.Value levelValue = (StringType.Value) arguments[0];
        String levelName = levelValue.value();
        try {
            LogLevel level = LogLevel.valueOf(levelName.toUpperCase());
            StringType.Value logValue = (StringType.Value) arguments[1];
            Assets.LOGGER.log(level, logValue.value());
            return new VoidType.Value(cursorState);
        } catch (IllegalArgumentException e) {
            String options = StringUtils.joinNiceLanguage(LogLevel.values(), true);
            String error = cursorState.createExceptionMessage("Illegal log level '" + levelName + "', available values are " + options);
            throw new IOException(error);
        }
    }
}
