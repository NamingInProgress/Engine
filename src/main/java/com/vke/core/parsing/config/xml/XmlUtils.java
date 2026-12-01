package com.vke.core.parsing.config.xml;

import com.vke.api.parsing.xml.node.XmlContent;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.utils.Infallible;

import java.io.IOException;

public class XmlUtils {
    public static XmlContent expectContent(XmlNode node, XmlContent content, String expected) throws IOException {
        String text = content.asStringOption().unwrapOrNull();
        if (text == null) {
            String error = String.format("Expected '%s' on <%s>", expected, node.getName());
            throwExceptionOnNode(node, error);
        }
        return content;
    }

    public static Infallible throwExceptionOnNode(XmlNode node, String message) throws IOException {
        String pos = node.describePositionInDoc();
        String error = String.format("%s:%n%s <<< HERE", message, pos);
        throw new IOException(error);
    }
}
