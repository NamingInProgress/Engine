package com.vke.core.parsing.config.utils;

import com.vke.api.parsing.xml.node.XmlContent;
import com.vke.utils.iter.helpers.option.Option;

public class SyntheticXmlContent implements XmlContent {
    private final String content;

    public SyntheticXmlContent(String content) {
        this.content = content;
    }

    @Override
    public Option<String> asStringOption() {
        return Option.some(content);
    }
}
