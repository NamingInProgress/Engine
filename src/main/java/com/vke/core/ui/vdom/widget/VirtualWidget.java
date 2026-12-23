package com.vke.core.ui.vdom.widget;

import com.vke.core.ui.vdom.Props;

public interface VirtualWidget {
    WidgetType<?> getType();
    Props getProps();
}
