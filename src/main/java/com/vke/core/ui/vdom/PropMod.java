package com.vke.core.ui.vdom;

public interface PropMod {
    void apply(Props props);

    record Setter<T>(Prop<T> prop, Binding<T> value) implements PropMod {
        @Override
        public void apply(Props props) {
            props.put(prop, value);
        }
    }
}
