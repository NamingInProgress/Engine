package com.vke.core.assets2.bundle;

import com.vke.core.Identifier;

import java.util.HashMap;

public class Bundles {
    private final String namespace;
    private final Bundle global;
    private final HashMap<String, Bundle> loaded;

    public Bundles(String namespace) {
        this.namespace = namespace;
        Identifier globalName = new Identifier(namespace, "<global>");
        this.global = new Bundle(globalName);
        this.loaded = new HashMap<>();
    }
}
