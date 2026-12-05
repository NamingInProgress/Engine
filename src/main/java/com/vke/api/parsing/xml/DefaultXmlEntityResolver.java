package com.vke.api.parsing.xml;

import com.vke.utils.iter.helpers.option.Option;

public class DefaultXmlEntityResolver implements XmlEntityResolver{
    @Override
    public Option<String> tryResolve(String entity) {
        String result = switch (entity) {
            case "quot" -> "\"";
            case "amp"  -> "&";
            case "apos" -> "'";
            case "lt"   -> "<";
            case "gt"   -> ">";
            default -> null;
        };
        return Option.useIfNotNull(result);
    }
}
