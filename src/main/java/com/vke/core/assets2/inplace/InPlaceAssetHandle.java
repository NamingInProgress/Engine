package com.vke.core.assets2.inplace;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.AssetMeta;
import com.vke.core.Context;
import com.vke.core.assets2.meta.BasicAssetMeta;

import java.io.IOException;

public class InPlaceAssetHandle<T> implements AssetHandle<T> {
    private final T value;
    private final BasicAssetMeta meta;

    public InPlaceAssetHandle(T value, BasicAssetMeta meta) {
        this.value = value;
        this.meta = meta;
    }

    @Override
    public T acquire(Context context) throws IOException {
        return value;
    }

    @Override
    public T get() {
        return value;
    }

    @Override
    public boolean isAvailable() {
        return true;
    }

    @Override
    public AssetMeta getMeta() {
        return meta;
    }

    @Override
    public void free() {

    }
}
