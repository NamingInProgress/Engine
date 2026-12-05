package com.vke.api.parsing.xml;

import com.vke.utils.iter.helpers.option.Option;

public interface XmlEntityResolver {
    Option<String> tryResolve(String entity);
}
