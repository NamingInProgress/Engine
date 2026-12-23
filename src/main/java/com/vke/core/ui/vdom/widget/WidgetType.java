package com.vke.core.ui.vdom.widget;

import com.vke.core.ui.Compositor;
import com.vke.core.ui.widgets.Widget;

public class WidgetType<W extends Widget> {
    private final String name;
    private final WidgetFactory<W> factory;

    public WidgetType(String name, WidgetFactory<W> factory) {
        this.name = name;
        this.factory = factory;
    }

    public W createWidget(Compositor compositor) {
        W widget = factory.create(compositor);
        widget.setType(this);
        return widget;
    }
}
