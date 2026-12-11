package com.vke.core.ui.widgets;

import com.vke.core.ui.vdom.Props;
import com.vke.core.ui.vdom.VirtualWidget;

public class VWidget implements VirtualWidget {
    private final Props props;

    public VWidget(Props props) {
        this.props = props;
    }
}
