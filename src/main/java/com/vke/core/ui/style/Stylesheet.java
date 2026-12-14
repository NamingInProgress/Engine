package com.vke.core.ui.style;

import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.core.color.Color;
import com.vke.core.ui.vdom.Prop;

public class Stylesheet {
    public static Prop<Color> COLOR = new Prop<>("color", Prop.VISUAL);
    public static Prop<Color> BG_COLOR = new Prop<>("bg-color", Prop.VISUAL);
}
