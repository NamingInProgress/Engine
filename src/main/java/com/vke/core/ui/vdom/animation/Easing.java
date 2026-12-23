package com.vke.core.ui.vdom.animation;

import com.vke.utils.FMath;

//chatgpt easings
public interface Easing {
    Easing NONE = t -> t;

    Easing SIN_IN = t -> 1f - FMath.fcos(t * FMath.PI2);
    Easing SIN_OUT = t -> FMath.fsin(t * FMath.PI2);
    Easing SIN = t -> (FMath.fsin((t - 0.5f) * FMath.PI) / 2f) + 0.5f;

    Easing QUAD_IN = t -> t * t;
    Easing QUAD_OUT = t -> t * (2f - t);
    Easing QUAD = t -> t < 0.5f ? 2f * t * t : 1f - (-2f * t + 2f) * (-2f * t + 2f) / 2f;

    Easing CUBIC_IN = t -> t * t * t;
    Easing CUBIC_OUT = t -> 1f - FMath.pow(1f - t, 3f);
    Easing CUBIC = t -> t < 0.5f ? 4f * t * t * t : 1f - FMath.pow(-2f * t + 2f, 3f) / 2f;

    Easing QUART_IN = t -> t * t * t * t;
    Easing QUART_OUT = t -> 1f - FMath.pow(1f - t, 4f);
    Easing QUART = t -> t < 0.5f ? 8f * t * t * t * t : 1f - FMath.pow(-2f * t + 2f, 4f) / 2f;

    Easing QUINT_IN = t -> t * t * t * t * t;
    Easing QUINT_OUT = t -> 1f - FMath.pow(1f - t, 5f);
    Easing QUINT = t -> t < 0.5f ? 16f * t * t * t * t * t : 1f - FMath.pow(-2f * t + 2f, 5f) / 2f;

    Easing EXPO_IN = t -> t == 0f ? 0f : FMath.pow(2f, 10f * t - 10f);
    Easing EXPO_OUT = t -> t == 1f ? 1f : 1f - FMath.pow(2f, -10f * t);
    Easing EXPO = t -> t == 0f ? 0f : t == 1f ? 1f : t < 0.5f ? FMath.pow(2f, 20f * t - 10f) / 2f : (2f - FMath.pow(2f, -20f * t + 10f)) / 2f;

    Easing CIRC_IN = t -> 1f - FMath.sqrt(1f - t * t);
    Easing CIRC_OUT = t -> FMath.sqrt(1f - (t - 1f) * (t - 1f));
    Easing CIRC = t -> t < 0.5f ? (1f - FMath.sqrt(1f - 4f * t * t)) / 2f : (FMath.sqrt(1f - FMath.pow(-2f * t + 2f, 2f)) + 1f) / 2f;

    Easing BACK_IN = backIn(1.70158f);
    Easing BACK_OUT = backOut(1.70158f);
    Easing BACK = back(1.70158f);

    Easing ELASTIC_IN = elasticIn(1f, 0.3f);
    Easing ELASTIC_OUT = elasticOut(1f, 0.3f);
    Easing ELASTIC = elastic(1f, 0.3f);

    Easing BOUNCE_OUT = t -> {
        float n = 7.5625f;
        float d = 2.75f;
        if (t < 1f / d) return n * t * t;
        if (t < 2f / d) { t -= 1.5f / d; return n * t * t + 0.75f; }
        if (t < 2.5f / d) { t -= 2.25f / d; return n * t * t + 0.9375f; }
        t -= 2.625f / d;
        return n * t * t + 0.984375f;
    };
    Easing BOUNCE_IN = t -> 1f - BOUNCE_OUT.ease(1f - t);
    Easing BOUNCE = t -> t < 0.5f ? (1f - BOUNCE_OUT.ease(1f - 2f * t)) / 2f : (1f + BOUNCE_OUT.ease(2f * t - 1f)) / 2f;

    Easing SMOOTH_STEP = t -> t * t * (3f - 2f * t);
    Easing SMOOTHER_STEP = t -> t * t * t * (t * (6f * t - 15f) + 10f);

    static Easing backIn(float overshoot) {
        return t -> (overshoot + 1f) * t * t * t - overshoot * t * t;
    }

    static Easing backOut(float overshoot) {
        return t -> 1f + (overshoot + 1f) * FMath.pow(t - 1f, 3f) + overshoot * FMath.pow(t - 1f, 2f);
    }

    static Easing back(float overshoot) {
        float c = overshoot * 1.525f;
        return t -> t < 0.5f
                ? (FMath.pow(2f * t, 2f) * ((c + 1f) * 2f * t - c)) / 2f
                : (FMath.pow(2f * t - 2f, 2f) * ((c + 1f) * (2f * t - 2f) + c) + 2f) / 2f;
    }

    static Easing elasticIn(float amplitude, float period) {
        return t -> {
            if (t == 0f || t == 1f) return t;
            float s = period / (2f * FMath.PI) * FMath.asin(1f / amplitude);
            return -(amplitude * FMath.pow(2f, 10f * (t - 1f)) * FMath.fsin((t - 1f - s) * FMath.PI2 / period));
        };
    }

    static Easing elasticOut(float amplitude, float period) {
        return t -> {
            if (t == 0f || t == 1f) return t;
            float s = period / (2f * FMath.PI) * FMath.asin(1f / amplitude);
            return amplitude * FMath.pow(2f, -10f * t) * FMath.fsin((t - s) * FMath.PI2 / period) + 1f;
        };
    }

    static Easing elastic(float amplitude, float period) {
        return t -> t < 0.5f
                ? elasticIn(amplitude, period).ease(2f * t) / 2f
                : elasticOut(amplitude, period).ease(2f * t - 1f) / 2f + 0.5f;
    }

    static Easing stack(Easing outer, Easing inner) {
        return t -> outer.ease(inner.ease(t));
    }

    float ease(float t);
}
