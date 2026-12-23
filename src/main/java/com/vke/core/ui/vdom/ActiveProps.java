package com.vke.core.ui.vdom;

import com.vke.core.ui.vdom.animation.Transition;
import com.vke.core.ui.widgets.Widget;
import com.vke.utils.io.Disposable;

import java.util.IdentityHashMap;
import java.util.function.Consumer;

public class ActiveProps implements Disposable, Binder {
    private final Widget host;
    private final IdentityHashMap<Prop<?>, ActiveProp<?>> props;
    private Props latest;

    public ActiveProps(Widget host) {
        this.host = host;
        this.props = new IdentityHashMap<>();
    }

    @SuppressWarnings("unchecked")
    public <T> T currentValue(Prop<T> prop) {
        ActiveProp<T> active = (ActiveProp<T>) props.get(prop);
        if (active == null) {
            return prop.getDefaultValue();
        }
        return active.current;
    }

    @Override
    public <T> void bind(Prop<T> prop, Consumer<T> cons) {
        if (props.containsKey(prop)) {
            return;
        }

        ActiveProp<T> active = new ActiveProp<>(prop, cons, host);
        props.put(prop, active);

        if (latest == null) {
            return;
        }

        Binding<T> binding = latest.binding(prop);
        if (binding != null) {
            active.bind(binding);
        }
        active.setTransition(latest.transition(prop));
    }

    @Override
    public void unbind(Prop<?> prop) {
        ActiveProp<?> removed = props.remove(prop);
        if (removed != null) {
            removed.free();
        }
    }

    public void update(Props update) {
        for (var entry : update.props()) {
            Prop<?> prop = entry.a();
            Binding<?> binding = entry.b();
            ActiveProp<?> active = props.get(prop);
            if (active != null) {
                active.bindQ(binding);
            }
        }
        for (var entry : update.transitions()) {
            Prop<?> prop = entry.a();
            Transition transition = entry.b();
            ActiveProp<?> active = props.get(prop);
            if (active != null) {
                active.setTransition(transition);
            }
        }
    }

    @Override
    public void free() {
        for (ActiveProp<?> activeProp : props.values()) {
            activeProp.free();
        }
    }
}
