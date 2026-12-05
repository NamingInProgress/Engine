package com.vke.api.parsing.xml.node;

import com.vke.utils.iter.helpers.option.Option;

public class XmlMissingContent implements XmlContent {
    @Override
    public Option<String> asStringOption() {
        return Option.none();
    }
}
