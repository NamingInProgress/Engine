package com.vke.core.assets2.assetfile.stage;

import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Value;

import java.io.IOException;

public non-sealed interface AssetMetaStage extends AssetStage {
    void applyForCandidate(AssetCandCtx ctx, AssetContext context, Value value) throws IOException;
}
