package com.vke.core.ui.style;

import com.vke.core.color.Color;
import com.vke.core.color.RgbColor;
import com.vke.core.ui.geometry.Transform;
import com.vke.core.ui.draw.widget.bg.BackgroundType;
import com.vke.core.ui.draw.widget.bg.Backgrounds;
import com.vke.core.ui.vdom.Prop;

public class WidgetProps {
    public static final Prop<Color> COLOR = new Prop<>("color", RgbColor.BLACK, Prop.VISUAL);
    public static final Prop<BackgroundType> BACKGROUND = new Prop<>("background", Backgrounds.SOLID, Prop.VISUAL);
    public static final Prop<Transform> TRANSFORM = new Prop<>("transform", Transform.IDENTITY, 0);
    public static final Prop<Integer> Z = Prop.intProp("z", Prop.VISUAL);

    public static final Prop<Float> RADIUS_TL_X = Prop.floatProp("radius-tl-x", Prop.VISUAL);
    public static final Prop<Float> RADIUS_TR_X = Prop.floatProp("radius-tr-x", Prop.VISUAL);
    public static final Prop<Float> RADIUS_BR_X = Prop.floatProp("radius-br-x", Prop.VISUAL);
    public static final Prop<Float> RADIUS_BL_X = Prop.floatProp("radius-bl-x", Prop.VISUAL);
    public static final Prop<Float> RADIUS_TL_Y = Prop.floatProp("radius-tl-y", Prop.VISUAL);
    public static final Prop<Float> RADIUS_TR_Y = Prop.floatProp("radius-tr-y", Prop.VISUAL);
    public static final Prop<Float> RADIUS_BR_Y = Prop.floatProp("radius-br-y", Prop.VISUAL);
    public static final Prop<Float> RADIUS_BL_Y = Prop.floatProp("radius-bl-y", Prop.VISUAL);
}
