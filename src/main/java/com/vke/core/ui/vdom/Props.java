package com.vke.core.ui.vdom;

import com.vke.utils.iter.helpers.option.Option;
import com.vke.utils.iter.helpers.option.Some;
import org.jetbrains.annotations.Nullable;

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

    @SuppressWarnings("unchecked")
    public <T> Option<T> get(Prop<T> prop) {
        Binding<T> binding = (Binding<T>) props.get(prop);
        if (binding == null) {
            return Option.none();
        }
        return Option.some(binding.snapshot());
    }

    public <T> @Nullable T getNullable(Prop<T> prop) {
        return get(prop).unwrapOrNull();
    }

    public boolean has(Prop<?> prop) {
        return props.containsKey(prop);
    }
}
