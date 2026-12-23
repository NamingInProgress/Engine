package com.vke.core.ui.vdom.animation;

import org.jetbrains.annotations.Nullable;

public interface Interpolator<T> {
    Interpolator<?> SNAPPING = (base, target, _, t) -> t > 0.5 ? target : base;

    Interpolator<Integer> INT = (base, target, _, t) -> (int) (base + (target - base) * t);
    Interpolator<Float> FLOAT = (base, target, _, t) -> base + (target - base) * t;
    Interpolator<Double> DOUBLE = (base, target, _, t) -> (double) (base + (target - base) * t);

    /// potentialInstance may be used instead of a new object to reduce global memory pollution :)
    T interpolate(T base, T target, @Nullable T potentialInstance, float t);

    static <X extends Interpolatee<X>> Interpolator<X> interpolating() {
        return (base, target, _, t) -> base.interpolate(target, t);
    }

    @SuppressWarnings("unchecked")
    static <X> Interpolator<X> snapping() {
        return (Interpolator<X>) SNAPPING;
    }
}
