package com.vke.core.assets2.assetfile.stage.builtin;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.Assets;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.core.assets2.assetfile.stage.AssetTransformer;
import com.vke.core.assets2.assetfile.stage.AssetTransformingStage;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.AssetData;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.assets2.data.UnresolvedAssetData;

import java.io.IOException;
import java.util.List;

public class Convert implements AssetTransformingStage {
    @Override
    public AssetTransformer produceTransformer(AssetCandCtx ctx, AssetContext context, Value value) throws IOException {
        StringType.Value protNameValue = StringType.I.convertFromValue(value, ctx, context);
        return new Transformer(ctx, context, protNameValue.value(), value.getCursorState());
    }

    private record Transformer(AssetCandCtx ctx, AssetContext context, String protocolName, SourceCursor.State cursorState) implements AssetTransformer {
        @Override
        public AssetData transform(AssetData data) throws IOException {
            return switch (data) {
                case ResolvedAssetData resolved -> {
                    String current = resolved.getProtocol();
                    List<AssetConverter> converters = context.getConverters().findConvertChainBFS(current, protocolName);
                    if (converters == null) {
                        String candName = ctx.getAssetName().toString();
                        String error = cursorState.createExceptionMessage(String.format("There was not a single path found, with which an asset (%s) of protocol '%s' could be converted to protocol '%s'.", candName, current, protocolName));
                        throw new IOException(error);
                    }
                    ResolvedAssetData d = resolved;
                    for (AssetConverter converter : converters) {
                        Identifier assetName = d.getAssetMeta().getAssetName();
                        Assets.LOGGER.trace("Converting " + assetName + " to " + protocolName + " using " + converter);
                        d = converter.convert(context, d);
                    }
                    yield d;
                }
                case UnresolvedAssetData _ -> {
                    String candName = ctx.getAssetName().toString();
                    String error = cursorState.createExceptionMessage(String.format("The asset '%s' was about to get converted to the protocol '%s', but it is actually not resolved yet which means your asset chain is flawed and you should rethink it.", candName, protocolName));
                    throw new IOException(error);
                }
            };
        }
    }
}
