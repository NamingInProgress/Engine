package com.vke.core.assets2.handle;

import com.vke.api.assets.AssetMeta;
import com.vke.api.assets.Protocols;
import com.vke.core.FileIdentifier;
import com.vke.core.assets2.data.AssetData;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.assets2.assetfile.stage.AssetTransformer;
import com.vke.core.assets2.data.UnresolvedAssetData;

import java.io.IOException;

public class TransformedAssetHandle<T> extends CacheOnceAssetHandle<T> {
    private final AssetMeta meta;
    private final AssetTransformer transformer;
    private final FileIdentifier fid;

    public TransformedAssetHandle(AssetMeta meta, AssetTransformer transformer, FileIdentifier fid) {
        this.meta = meta;
        this.transformer = transformer;
        this.fid = fid;
    }

    @Override
    protected T acquireValue() throws IOException {
        AssetData data = new UnresolvedAssetData(Protocols.PLAIN, fid, meta);
        data = transformer.transform(data);
        if (data instanceof ResolvedAssetData resolvedData) {
            return resolvedData.getDataAs();
        } else {
            throw new IOException("Asset " + fid + " was not resolved at the end of the execution chain!");
        }
    }

    @Override
    public AssetMeta getMeta() {
        return meta;
    }
}
