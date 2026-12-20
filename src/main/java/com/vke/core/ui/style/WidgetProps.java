package com.vke.core.ui.style;

import com.vke.core.color.Color;
import com.vke.core.ui.geometry.Transform;
import com.vke.core.ui.style.bg.Background;
import com.vke.core.ui.vdom.Prop;

public class WidgetProps {
    public static Prop<Color> COLOR = new Prop<>("color", Prop.VISUAL);
    public static Prop<Background> BACKGROUND = new Prop<>("background", Prop.VISUAL);
    public static Prop<Transform> TRANSFORM = new Prop<>("transform", 0);
    public static Prop<Integer> Z = new Prop<>("z", Prop.VISUAL);
}
