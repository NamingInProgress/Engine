package com.vke.core.assets2.assetfile.stage.builtin;

import com.vke.api.assets.Protocols;
import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.stage.AssetTransformer;
import com.vke.core.assets2.assetfile.stage.AssetTransformingStage;
import com.vke.core.assets2.data.AssetData;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.assets2.data.UnresolvedAssetData;

import java.io.IOException;

public class Mkfid implements AssetTransformingStage {
    @Override
    public AssetTransformer produceTransformer(AssetCandCtx ctx, AssetContext context, Value value) throws IOException {
        return new Transformer(value.getCursorState());
    }

    private record Transformer(SourceCursor.State cursorState) implements AssetTransformer {
        @Override
        public AssetData transform(AssetData data) throws IOException {
            return switch (data) {
                case ResolvedAssetData res -> {
                    String error = cursorState.createExceptionMessage("This asset is already resolved.");
                    throw new IOException(error);
                }
                case UnresolvedAssetData udata -> new ResolvedAssetData(Protocols.FID, udata.fid(), udata.getAssetMeta());
            };
        }
    }
}
