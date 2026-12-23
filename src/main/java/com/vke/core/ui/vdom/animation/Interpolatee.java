package com.vke.core.ui.vdom.animation;

public interface Interpolatee<T extends Interpolatee<T>> {
    T interpolate(T target, float t);

    default Interpolator<T> getInterpolator() {
        return Interpolator.interpolating();
    }
}
