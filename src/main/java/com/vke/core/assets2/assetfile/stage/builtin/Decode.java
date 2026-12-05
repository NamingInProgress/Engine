package com.vke.core.assets2.assetfile.stage.builtin;

import com.vke.api.file.Decoder;
import com.vke.api.file.Decoders;
import com.vke.api.parsing.SourceCursor;
import com.vke.core.FileIdentifier;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.Assets;
import com.vke.core.assets2.assetfile.block.Block;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.function.types.BLockType;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.core.assets2.assetfile.stage.AssetTransformer;
import com.vke.core.assets2.assetfile.stage.AssetTransformingStage;
import com.vke.core.assets2.data.AssetData;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.assets2.data.UnresolvedAssetData;
import com.vke.utils.Utils;

import java.io.IOException;

public class Decode implements AssetTransformingStage {
    @Override
    public AssetTransformer produceTransformer(AssetCandCtx ctx, AssetContext context, Value value) throws IOException {
        BLockType.Value blockVal = BLockType.I.convertFromValue(value, ctx, context);
        Block block = blockVal.block();
        Value decNameVal = block.expectValue("decoder");
        Value targetVal = block.expectValue("target");
        StringType.Value decNameValue = StringType.I.convertFromValue(decNameVal, ctx, context);
        StringType.Value targetValue = StringType.I.convertFromValue(targetVal, ctx, context);
        return new Transformer(decNameValue.value(), targetValue.value(), decNameVal.getCursorState(), context);
    }

    private record Transformer(String decoderName, String targetProtocol, SourceCursor.State cursorState, AssetContext context) implements AssetTransformer {
        @Override
        public AssetData transform(AssetData data) throws IOException {
            return switch (data) {
                case ResolvedAssetData res -> res;
                case UnresolvedAssetData(_, FileIdentifier fid, _) -> {
                    Decoder<?> decoder = Decoders.make(decoderName);
                    if (decoder == null) {
                        String error = cursorState.createExceptionMessage("Illegal decoder '" + decoderName + "'! Please choose a different one in the future!");
                        throw new IOException(error);
                    }
                    Assets.LOGGER.trace("Decoding " + fid + " using " + decoderName);
                    Object decoded = Utils.chainExceptions(() -> decoder.decode(context, fid));
                    yield new ResolvedAssetData(targetProtocol, decoded, data.getAssetMeta());
                }
            };
        }
    }
}
