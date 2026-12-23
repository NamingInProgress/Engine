package com.vke.core.ui.vdom;

import com.vke.core.ui.vdom.animation.Transition;

public interface PropMod {
    void apply(Props props);

    record Setter<T>(Prop<T> prop, Binding<T> value) implements PropMod {
        @Override
        public void apply(Props props) {
            props.put(prop, value);
        }
    }

    record SetTransition<T>(Prop<T> prop, Transition transition) implements PropMod {

        @Override
        public void apply(Props props) {
            props.putTransition(prop, transition);
        }
    }

    record SetKey(Object key) implements PropMod {
        @Override
        public void apply(Props props) {
            props.setKey(key);
        }
    }
}
