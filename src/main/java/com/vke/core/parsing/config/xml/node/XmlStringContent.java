package com.vke.core.parsing.config.xml.node;

import com.vke.api.parsing.xml.node.XmlContent;
import com.vke.utils.iter.helpers.option.Option;

public class XmlStringContent implements XmlContent {
    private final String content;

    public XmlStringContent(String content) {
        this.content = content;
    }

    @Override
    public Option<String> asStringOption() {
        return Option.some(content);
    }
}
