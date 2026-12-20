package com.vke.core.ui.widgets;

import com.vke.core.ui.Compositor;
import com.vke.core.ui.vdom.Prop;
import com.vke.core.ui.vdom.Props;
import com.vke.utils.iter.helpers.option.Some;

public class Box extends Widget {
    public static final Prop<Integer> WIDTH = new Prop<>("width", Prop.LAYOUT);
    public static final Prop<Integer> HEIGHT = new Prop<>("height", Prop.LAYOUT);

    public Box(Compositor compositor, Props props) {
        super(compositor, props);
    }

    @Override
    public void applyProps(Props props) {
        super.applyProps(props);

        if (props.get(WIDTH) instanceof Some(Integer value)) {
            clip.w = value;
        }
        if (props.get(HEIGHT) instanceof Some(Integer value)) {
            clip.h = value;
        }
    }
}
