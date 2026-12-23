package com.vke.core.ui.vdom.animation;

import com.vke.core.ui.vdom.ActiveProp;
import org.jetbrains.annotations.Nullable;

public class Animation<T> {
    private final ActiveProp<T> prop;
    private final Interpolator<T> interpolator;
    private final Transition transition;

    private long start;
    private @Nullable T last;
    private final T original;
    private boolean hasEnded;

    public Animation(ActiveProp<T> prop, Interpolator<T> interpolator, Transition transition) {
        this.prop = prop;
        this.original = prop.current;
        this.interpolator = interpolator;
        this.transition = transition;
    }

    public void start() {
        start = System.currentTimeMillis();
    }

    private float getT() {
        long now = System.currentTimeMillis();
        long currDuration = now - start;
        return (float) ((double) currDuration / (double) transition.getDurationMs());
    }

    public boolean tick() {
        if (hasEnded) {
            return true;
        }
        float t = getT();
        t = Math.min(1f, t);
        float mapped = transition.getEasing().ease(t);
        //System.out.println("mapped: " + mapped);
        last = interpolator.interpolate(original, prop.target, last, mapped);
        prop.setValue(last);
        if (t >= 1) {
            hasEnded = true;
        }
        return hasEnded;
    }

    public boolean hasEnded() {
        return hasEnded;
    }

    public void cancel() {
        hasEnded = true;
        prop.current = prop.target;
    }
}
