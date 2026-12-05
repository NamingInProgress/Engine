package com.vke.core.assets2.assetfile.stage;

import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Block;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.utils.iter.helpers.option.Option;

import java.io.IOException;

public non-sealed interface AssetExecutingStage extends AssetStage{
    Option<Block> computeExecutingBlock(AssetCandCtx ctx, AssetContext context, Value value) throws IOException;
}
