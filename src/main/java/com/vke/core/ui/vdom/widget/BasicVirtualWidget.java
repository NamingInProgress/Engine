package com.vke.core.ui.vdom.widget;

import com.vke.core.ui.vdom.Props;

public record BasicVirtualWidget(WidgetType<?> type, Props props) implements VirtualWidget {
    @Override
    public WidgetType<?> getType() {
        return type;
    }

    @Override
    public Props getProps() {
        return props;
    }
}
