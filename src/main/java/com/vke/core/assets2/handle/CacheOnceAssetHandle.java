package com.vke.core.assets2.handle;

import com.vke.api.assets.AssetHandle;
import com.vke.core.Context;
import com.vke.utils.io.Disposable;
import com.vke.utils.iter.helpers.option.Option;

import java.io.IOException;

public abstract class CacheOnceAssetHandle<T> implements AssetHandle<T> {
    private Option<T> cache;

    public CacheOnceAssetHandle() {
        this.cache = Option.none();
    }

    @Override
    public T acquire(Context context) throws IOException {
        if (isAvailable()) {
            return get();
        }
        T val = acquireValue();
        cache = Option.some(val);
        return val;
    }

    protected abstract T acquireValue() throws IOException;

    @Override
    public T get() {
        return cache.expect("AssetHandle is not acquired");
    }

    @Override
    public boolean isAvailable() {
        return cache.isSome();
    }

    @Override
    public void free() {
        if (isAvailable()) {
            T val = get();
            if (val instanceof Disposable dsp) {
                dsp.free();
            }
        }
        cache = Option.none();
    }
}
