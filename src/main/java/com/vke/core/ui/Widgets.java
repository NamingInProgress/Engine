package com.vke.core.ui;

import com.vke.core.ui.signal.RSignal;
import com.vke.core.ui.vdom.Binding;
import com.vke.core.ui.vdom.Props;
import com.vke.core.ui.vdom.PropMod;
import com.vke.core.ui.vdom.widget.BasicVirtualWidget;
import com.vke.core.ui.vdom.widget.VirtualWidget;
import com.vke.core.ui.widgets.Label;
import com.vke.utils.iter.Iter;
import com.vke.utils.types.Into;

import java.util.List;
import java.util.function.Function;

public class Widgets {
    public static PropMod keyed(Object key) {
        return new PropMod.SetKey(key);
    }

    public static PropMod unkeyed() {
        return new PropMod.SetKey(null);
    }

    public static Binding<List<VirtualWidget>> each(List<VirtualWidget> items) {
        return new Binding.Const<>(items);
    }

    public static <T> Binding<List<VirtualWidget>> each(List<T> items, Function<T, VirtualWidget> mapper) {
        return each(Iter.of(items).map(mapper).collectToList());
    }

    public static Binding<List<VirtualWidget>> each(RSignal<List<VirtualWidget>> items) {
        return new Binding.Reactive<>(items);
    }

    public static <T> Binding<List<VirtualWidget>> each(RSignal<List<T>> items, Function<T, VirtualWidget> mapper) {
        return each(items.map(l -> Iter.of(l).map(mapper).collectToList()));
    }

    public static VirtualWidget label(String text, PropMod... mods) {
        return label(Binding.of(text), mods);
    }

    public static VirtualWidget label(Into<Binding<String>> text, PropMod... mods) {
        Props props = new Props(mods);
        props.put(Label.TEXT, text.into());
        return new BasicVirtualWidget(Label.TYPE, props);
    }

    public static VirtualWidget row(List<VirtualWidget> items, PropMod... mods) {
        return row(Binding.of(items), mods);
    }

    public static VirtualWidget row(Binding<List<VirtualWidget>> items, PropMod... mods) {
        Props props = new Props(mods);
        return null;
    }
}
