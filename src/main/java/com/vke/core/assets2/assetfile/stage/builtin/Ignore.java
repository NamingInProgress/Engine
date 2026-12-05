package com.vke.core.assets2.assetfile.stage.builtin;

import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Block;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.stage.AssetExecutingStage;
import com.vke.utils.iter.helpers.option.Option;

import java.io.IOException;

public class Ignore implements AssetExecutingStage {
    @Override
    public Option<Block> computeExecutingBlock(AssetCandCtx ctx, AssetContext context, Value value) throws IOException {
        return Option.none();
    }
}
