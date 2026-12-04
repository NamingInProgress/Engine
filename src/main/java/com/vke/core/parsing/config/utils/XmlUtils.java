package com.vke.core.parsing.config.utils;

import com.vke.api.parsing.xml.node.XmlContent;
import com.vke.api.parsing.xml.node.XmlMissingContent;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;
import com.vke.utils.Infallible;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.*;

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

    public static XmlNode merge(@Nullable XmlNode d1, @Nullable XmlNode d2) {
        if (d1 == null && d2 == null) return null;
        if (d1 == null) return d2;
        if (d2 == null) return d1;

        Identifier name = new Identifier(XmlNode.DEFAULT_NAMESPACE, "merge-" + d1.getName().getPath() + "-and-" + d2.getName().getPath());

        List<XmlNode> children = new ArrayList<>(d1.down().size() + d2.down().size());
        children.addAll(d1.down());
        children.addAll(d2.down());

        XmlContent content = new XmlMissingContent();
        if (d1.getContent().has()) {
            String contentStr = d1.getContentText();
            if (d2.getContent().has()) {
                contentStr += d2.getContentText();
            }
            content = new SyntheticXmlContent(contentStr);
        }

        Map<Identifier, XmlContent> attrs = new HashMap<>();
        attrs.putAll(d1.getAttrs());
        attrs.putAll(d2.getAttrs());

        //this algorithm guarantees that a proper parent is chosen
        XmlNode parent = new Random().nextBoolean() ? d1 : d2;

        return new SyntheticXmlNode(name, content, attrs, parent, children);
    }

    public static XmlNode emptyNode() {
        return new SyntheticXmlNode(new Identifier(XmlNode.DEFAULT_NAMESPACE, ""), new XmlMissingContent(), Map.of(), null, List.of());
    }
}
