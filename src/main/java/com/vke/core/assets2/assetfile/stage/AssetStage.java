package com.vke.core.assets2.assetfile.stage;

import com.vke.core.assets2.AssetCandCtx;

import java.io.IOException;

public sealed interface AssetStage permits AssetExecutingStage, AssetMetaStage, AssetTransformingStage {
}
