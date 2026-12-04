package com.vke.core.assets2.assetfile.stage;

import com.vke.core.assets2.data.AssetData;
import com.vke.core.assets2.data.ResolvedAssetData;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class ChainedTransformer implements AssetTransformer {
    private final List<AssetTransformer> transformers;

    public ChainedTransformer() {
        this.transformers = new ArrayList<>();
    }

    public void chainTransformer(AssetTransformer transformer) {
        this.transformers.add(transformer);
    }

    @Override
    public AssetData transform(AssetData data) throws IOException {
        AssetData d = data;
        for (AssetTransformer transformer : transformers) {
            d = transformer.transform(d);
        }
        return d;
    }
}
