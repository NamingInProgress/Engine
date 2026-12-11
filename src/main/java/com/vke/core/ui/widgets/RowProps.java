package com.vke.core.ui.widgets;

import com.vke.core.ui.vdom.Prop;
import com.vke.core.ui.vdom.VirtualWidget;

import java.util.List;

public class RowProps {
    public static final Prop<List<VirtualWidget>> CHILDREN = new Prop<>("children", Prop.VISUAL | Prop.LAYOUT);
}
