package com.vke.core.ui.widgets;

import com.vke.core.ui.Compositor;
import com.vke.core.ui.vdom.Prop;
import com.vke.core.ui.vdom.widget.WidgetType;

public class Label extends Widget{
    public static final WidgetType<Label> TYPE = new WidgetType<>("label", Label::new);

    public static final Prop<String> TEXT = new Prop<>("text", "", Prop.VISUAL | Prop.LAYOUT);

    public Label(Compositor compositor) {
        super(compositor);
    }
}
