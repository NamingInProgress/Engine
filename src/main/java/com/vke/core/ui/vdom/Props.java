package com.vke.core.ui.vdom;

import java.util.IdentityHashMap;
import java.util.Map;

public class Props {
    private final Map<Prop<?>, Binding<?>> props;

    public Props() {
        this.props = new IdentityHashMap<>();
    }

    public Props(PropMod... modifiers) {
        this.props = new IdentityHashMap<>(modifiers.length);
        for (PropMod modifier : modifiers) {
            modifier.apply(this);
        }
    }

    public <T> void put(Prop<T> prop, Binding<T> value) {
        props.put(prop, value);
    }
}
