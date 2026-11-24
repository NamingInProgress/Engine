package com.vke.api.parsing.xml;

import com.vke.api.parsing.Parser;

import java.util.Map;

public interface XmlParser extends Parser<XmlDocument> {
    void setExternalEntities(Map<? extends CharSequence, ? extends CharSequence> entities);
}
