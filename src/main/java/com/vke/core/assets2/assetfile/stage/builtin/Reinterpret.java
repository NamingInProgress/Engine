package com.vke.core.assets2.assetfile.stage.builtin;

import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.core.assets2.assetfile.stage.AssetTransformer;
import com.vke.core.assets2.assetfile.stage.AssetTransformingStage;
import com.vke.core.assets2.data.AssetData;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.assets2.data.UnresolvedAssetData;

import java.io.IOException;

public class Reinterpret implements AssetTransformingStage {
    @Override
    public AssetTransformer produceTransformer(AssetCandCtx ctx, AssetContext context, Value value) throws IOException {
        StringType.Value val = StringType.I.convertFromValue(value, ctx, context);
        return new Transformer(val.value());
    }

    private record Transformer(String target) implements AssetTransformer {

        @Override
        public AssetData transform(AssetData data) throws IOException {
            return switch (data) {
                case ResolvedAssetData resolved -> resolved.reinterpret(target);
                case UnresolvedAssetData unresolved -> new UnresolvedAssetData(target, unresolved.fid(), unresolved.getAssetMeta());
            };
        }
    }
}
