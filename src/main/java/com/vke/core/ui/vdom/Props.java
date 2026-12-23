package com.vke.core.ui.vdom;

import com.vke.core.ui.vdom.animation.Transition;
import com.vke.utils.iter.Iter;
import com.vke.utils.iter.helpers.option.Option;
import com.vke.utils.tuple.T2;
import org.jetbrains.annotations.Nullable;

import java.util.IdentityHashMap;
import java.util.Map;

public class Props {
    private final Map<Prop<?>, Binding<?>> props;
    private final Map<Prop<?>, Transition> transitions;
    private Object key;

    public Props() {
        this.props = new IdentityHashMap<>();
        this.transitions = new IdentityHashMap<>();
    }

    public Props(PropMod... modifiers) {
        this();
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

    public Iter<T2<Prop<?>, Binding<?>>> props() {
        return Iter.of(props.entrySet()).map(entry -> new T2<>(entry.getKey(), entry.getValue()));
    }

    public Iter<T2<Prop<?>, Transition>> transitions() {
        return Iter.of(transitions.entrySet()).map(entry -> new T2<>(entry.getKey(), entry.getValue()));
    }

    public <T> void putTransition(Prop<T> prop, @Nullable Transition transition) {
        if (transition == null) {
            transitions.remove(prop);
        } else {
            transitions.put(prop, transition);
        }
    }

    public void setKey(Object key) {
        this.key = key;
    }

    public Object getKey() {
        return key;
    }

    @SuppressWarnings("unchecked")
    public <T> Binding<T> binding(Prop<T> prop) {
        return (Binding<T>) props.get(prop);
    }

    public Transition transition(Prop<?> prop) {
        return transitions.get(prop);
    }
}
