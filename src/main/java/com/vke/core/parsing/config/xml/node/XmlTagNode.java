package com.vke.core.parsing.config.xml.node;

import com.vke.api.parsing.SourceCursor;
import com.vke.api.parsing.xml.node.XmlContent;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;

public class XmlTagNode extends XmlAbstractNode {
    private XmlContent content = XmlContent.MISSING;
    private final SourceCursor.State cursorState;

    public XmlTagNode(Identifier name, XmlNode parent, SourceCursor.State cursorState) {
        super(name, parent);
        this.cursorState = cursorState;
    }

    public void setContent(XmlContent content) {
        if (this.content != XmlContent.MISSING && this.content.asStringOption().isSome()) {
            String previous = this.content.asString();
            if (content.asStringOption().isSome()) {
                String now = content.asString();
                this.content = new XmlStringContent(previous + now);
                return;
            }
        }
        this.content = content;
    }

    @Override
    public XmlContent getContent() {
        return content;
    }

    @Override
    public String describePositionInDoc() {
        return "at file " + cursorState.createPositionDescription() + ":\n" + cursorState.buildHistory();
    }
}
