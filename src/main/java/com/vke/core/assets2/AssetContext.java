package com.vke.core.assets2;

import com.vke.core.Context;
import com.vke.core.ContextWrapper;

import java.util.HashMap;

public class AssetContext extends ContextWrapper {
    private final HashMap<String, AssetProtocol<?>> protocols;

    public AssetContext(Context baseContext) {
        super(baseContext);
        this.protocols = new HashMap<>();
    }

    public void registerProtocol(String name, AssetProtocol<?> protocol) {
        this.protocols.put(name, protocol);
    }

    public AssetProtocol<?> resolveProtocol(String name) {
        return protocols.get(name);
    }
}
