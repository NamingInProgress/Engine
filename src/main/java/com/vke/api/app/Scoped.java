package com.vke.api.app;

import com.vke.utils.functionalinterface.FaultyFunction;

import java.io.IOException;
import java.util.Collection;
import java.util.HashMap;
import java.util.function.Function;

public class Scoped<T> {
    private final HashMap<String, T> byNamespace;
    private final FaultyFunction<String, T, IOException> creator;

    public Scoped(FaultyFunction<String, T, IOException> creator) {
        this.creator = creator;
        this.byNamespace = new HashMap<>();
    }

    public T forNamespace(String namespace) throws IOException {
        T tried = byNamespace.get(namespace);
        if (tried == null) {
            tried = creator.apply(namespace);
            byNamespace.put(namespace, tried);
        }
        return tried;
    }

    public T lowkForNamespace(String namespace) {
        return byNamespace.get(namespace);
    }

    public Collection<T> all() {
        return byNamespace.values();
    }
}
