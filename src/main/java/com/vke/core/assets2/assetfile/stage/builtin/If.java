package com.vke.core.assets2.assetfile.stage.builtin;

import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Block;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.function.types.BLockType;
import com.vke.core.assets2.assetfile.function.types.IntType;
import com.vke.core.assets2.assetfile.stage.AssetExecutingStage;
import com.vke.utils.iter.helpers.option.Option;

import java.io.IOException;

public class If implements AssetExecutingStage {
    @Override
    public Option<Block> computeExecutingBlock(AssetCandCtx ctx, AssetContext context, Value value) throws IOException {
        BLockType.Value blockVal = BLockType.I.convertFromValue(value, ctx, context);
        Block block = blockVal.block();
        IntType.Value condVal = IntType.I.convertFromValue(block.expectValue("cond"), ctx, context);
        int cond = condVal.value();

        Value thenValue = block.tryFindValue("then");
        if (thenValue != null && cond > 0) {
            BLockType.Value thenVal = BLockType.I.convertFromValue(thenValue, ctx, context);
            return Option.some(thenVal.block());
        }
        Value elseValue = block.tryFindValue("else");
        if (elseValue != null && cond == 0) {
            BLockType.Value elseVal = BLockType.I.convertFromValue(elseValue, ctx, context);
            return Option.some(elseVal.block());
        }
        return Option.none();
    }
}
