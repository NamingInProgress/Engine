package com.vke.core.assets2.assetfile.stage.builtin;

import com.vke.core.Identifier;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.core.assets2.assetfile.stage.AssetMetaStage;

import java.io.IOException;

public class Rename implements AssetMetaStage {
    @Override
    public void applyForCandidate(AssetCandCtx ctx, AssetContext context, Value value) throws IOException {
        StringType.Value nameValue = StringType.I.convertFromValue(value, ctx, context);
        String name = nameValue.value();
        Identifier newAssetName = new Identifier(ctx.getAssetName().getNamespace(), name);
        ctx.setAssetName(newAssetName);
    }
}
