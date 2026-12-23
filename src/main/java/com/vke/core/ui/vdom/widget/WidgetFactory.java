package com.vke.core.ui.vdom.widget;

import com.vke.core.ui.Compositor;
import com.vke.core.ui.widgets.Widget;

public interface WidgetFactory<W extends Widget> {
    W create(Compositor compositor);
}
