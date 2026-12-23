package com.vke.core.ui.vdom;

import com.vke.core.ui.signal.RSignal;
import com.vke.core.ui.vdom.animation.Interpolatee;
import com.vke.core.ui.vdom.animation.Interpolator;
import org.jetbrains.annotations.Nullable;

public class Prop<T> {
    public static final int VISUAL = 1;
    public static final int LAYOUT = 2;

    private final String name;
    private final int invalidates;
    private final T defaultValue;
    private final Interpolator<T> interpolator;

    public Prop(String name, T defaultValue, int invalidates, @Nullable Interpolator<T> interpolator) {
        this.name = name;
        this.invalidates = invalidates;
        this.defaultValue = defaultValue;
        this.interpolator = interpolator != null ? interpolator : Interpolator.snapping();
    }

    public Prop(String name, T defaultValue, int invalidates) {
        this(name, defaultValue, invalidates, null);
    }

    public static Prop<Integer> intProp(String name, int defaultValue, int invalidates) {
        return new Prop<>(name, defaultValue, invalidates, Interpolator.INT);
    }

    public static Prop<Integer> intProp(String name, int invalidates) {
        return intProp(name, 0, invalidates);
    }

    public static Prop<Float> floatProp(String name, float defaultValue, int invalidates) {
        return new Prop<>(name, defaultValue, invalidates, Interpolator.FLOAT);
    }

    public static Prop<Float> floatProp(String name, int invalidates) {
        return floatProp(name, 0, invalidates);
    }

    public static Prop<Double> doubleProp(String name, double defaultValue, int invalidates) {
        return new Prop<>(name, defaultValue, invalidates, Interpolator.DOUBLE);
    }

    public static Prop<Double> doubleProp(String name, int invalidates) {
        return doubleProp(name, 0, invalidates);
    }

    public static Prop<Boolean> boolProp(String name, boolean defaultValue, int invalidates) {
        return new Prop<>(name, defaultValue, invalidates, Interpolator.snapping());
    }

    public static Prop<Boolean> boolProp(String name, int invalidates) {
        return boolProp(name, false, invalidates);
    }

    public static <X extends Interpolatee<X>> Prop<X> interpolatableProp(String name, X defaultValue, int invalidates) {
        return new Prop<>(name, defaultValue, invalidates, defaultValue == null ? Interpolator.interpolating() : defaultValue.getInterpolator());
    }

    public String getName() {
        return name;
    }

    public T getDefaultValue() {
        return defaultValue;
    }

    public int getInvalidates() {
        return invalidates;
    }

    public Interpolator<T> getInterpolator() {
        return interpolator;
    }

    public PropMod set(T value) {
        return new PropMod.Setter<>(this, new Binding.Const<>(value));
    }

    public PropMod set(RSignal<T> value) {
        return new PropMod.Setter<>(this, new Binding.Reactive<>(value));
    }

    public PropMod set(Binding<T> value) {
        return new PropMod.Setter<>(this, value);
    }
}
