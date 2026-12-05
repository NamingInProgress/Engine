package com.vke.core.parsing.config.xml;

import com.vke.api.app.Namespace;
import com.vke.api.parsing.xml.XmlEntityResolver;
import com.vke.utils.iter.helpers.option.Option;

public class NamespaceEntityResolver implements XmlEntityResolver {
    private final Namespace namespace;

    public NamespaceEntityResolver(Namespace namespace) {
        this.namespace = namespace;
    }

    @Override
    public Option<String> tryResolve(String entity) {
        if ("ns".equals(entity)) {
            return Option.some(namespace.getName());
        }
        return Option.none();
    }
}
