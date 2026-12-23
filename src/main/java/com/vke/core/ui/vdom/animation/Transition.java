package com.vke.core.ui.vdom.animation;

import com.vke.core.ui.vdom.Prop;
import com.vke.core.ui.vdom.PropMod;
import org.jetbrains.annotations.Nullable;

public class Transition {
    private final int durationMs;
    private final Easing easing;

    private Transition(int durationMs, @Nullable Easing easing) {
        this.durationMs = durationMs;
        this.easing = easing != null ? easing : Easing.NONE;
    }

    public int getDurationMs() {
        return durationMs;
    }

    public Easing getEasing() {
        return easing;
    }

    public static <T> PropMod on(Prop<T> prop, int durationMs, @Nullable Easing easing) {
        return new PropMod.SetTransition<>(prop, new Transition(durationMs, easing));
    }

    public static <T> PropMod on(Prop<T> prop, int durationMs) {
        return on(prop, durationMs, null);
    }

    public static <T> PropMod on(Prop<T> prop) {
        return new PropMod.SetTransition<>(prop, null);
    }
}
