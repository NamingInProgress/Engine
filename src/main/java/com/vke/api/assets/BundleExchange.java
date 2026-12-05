package com.vke.api.assets;

import com.vke.core.Identifier;

import java.io.IOException;
import java.util.Collection;

public interface BundleExchange {
    void load(Identifier bundle);
    void loadAll(Collection<Identifier> bundles);

    void forceUnload(Identifier bundle);
    void forceUnload(Collection<Identifier> bundles);

    void commit() throws IOException;

    void setOnCompleteCallback(Runnable onLoadingComplete);
}
