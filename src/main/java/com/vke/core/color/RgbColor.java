package com.vke.core.color;

import com.vke.api.rendering.abstraction.draw.SelfPuttable;
import com.vke.api.rendering.abstraction.renderer.data.RenderingEncoder;
import com.vke.core.ui.vdom.animation.Interpolatee;
import com.vke.core.ui.vdom.animation.Interpolator;
import org.jetbrains.annotations.Nullable;

import java.util.Arrays;

public class RgbColor extends Color implements SelfPuttable, Interpolatee<RgbColor> {

    public static final RgbColor INVALID = new RgbColor(-1, -1, -1, -1);
    public static final RgbColor BLACK = new RgbColor(0, 0, 0);
    public static final RgbColor WHITE = new RgbColor(1, 1, 1);
    public static final RgbColor VKE = new RgbColor(0.2f, 0.3f, 0.3f);
    public static final RgbColor RED = new RgbColor(1, 0, 0);
    public static final RgbColor GREEN = new RgbColor(0, 1, 0);
    public static final RgbColor BLUE = new RgbColor(0, 0, 1);
    public static final RgbColor YELLOW = new RgbColor(1, 1, 0);
    public static final RgbColor CYAN = new RgbColor(0, 1, 1);
    public static final RgbColor MAGENTA = new RgbColor(1, 0, 1);
    public static final RgbColor ORANGE = new RgbColor(1.0f, 0.647f, 0.0f);
    public static final RgbColor PURPLE = new RgbColor(0.5f, 0.0f, 0.5f);
    public static final RgbColor PINK = new RgbColor(1.0f, 0.753f, 0.796f);
    public static final RgbColor BROWN = new RgbColor(0.647f, 0.165f, 0.165f);
    public static final RgbColor GRAY = new RgbColor(0.502f, 0.502f, 0.502f);
    public static final RgbColor LIGHT_GRAY = new RgbColor(0.827f, 0.827f, 0.827f);
    public static final RgbColor DARK_GRAY = new RgbColor(0.25f, 0.25f, 0.25f);
    public static final RgbColor SILVER = new RgbColor(0.753f, 0.753f, 0.753f);
    public static final RgbColor GOLD = new RgbColor(1.0f, 0.843f, 0.0f);
    public static final RgbColor NAVY = new RgbColor(0.0f, 0.0f, 0.502f);
    public static final RgbColor TEAL = new RgbColor(0.0f, 0.502f, 0.502f);
    public static final RgbColor OLIVE = new RgbColor(0.502f, 0.502f, 0.0f);
    public static final RgbColor MAROON = new RgbColor(0.502f, 0.0f, 0.0f);
    public static final RgbColor LIME = new RgbColor(0.0f, 1.0f, 0.0f);
    public static final RgbColor AQUA = new RgbColor(0.0f, 1.0f, 1.0f);
    public static final RgbColor FUCHSIA = new RgbColor(1.0f, 0.0f, 1.0f);
    public static final RgbColor INDIGO = new RgbColor(0.294f, 0.0f, 0.51f);
    public static final RgbColor VIOLET = new RgbColor(0.933f, 0.51f, 0.933f);
    public static final RgbColor CORAL = new RgbColor(1.0f, 0.498f, 0.314f);
    public static final RgbColor SALMON = new RgbColor(0.98f, 0.502f, 0.447f);
    public static final RgbColor TOMATO = new RgbColor(1.0f, 0.388f, 0.278f);
    public static final RgbColor CRIMSON = new RgbColor(0.863f, 0.078f, 0.235f);
    public static final RgbColor FIREBRICK = new RgbColor(0.698f, 0.133f, 0.133f);
    public static final RgbColor CHOCOLATE = new RgbColor(0.824f, 0.412f, 0.118f);
    public static final RgbColor TAN = new RgbColor(0.824f, 0.706f, 0.549f);
    public static final RgbColor BEIGE = new RgbColor(0.961f, 0.961f, 0.863f);
    public static final RgbColor IVORY = new RgbColor(1.0f, 1.0f, 0.941f);
    public static final RgbColor LINEN = new RgbColor(0.98f, 0.941f, 0.902f);
    public static final RgbColor KHAKI = new RgbColor(0.941f, 0.902f, 0.549f);
    public static final RgbColor WHEAT = new RgbColor(0.961f, 0.871f, 0.702f);
    public static final RgbColor PEACH = new RgbColor(1.0f, 0.855f, 0.725f);
    public static final RgbColor APRICOT = new RgbColor(0.984f, 0.808f, 0.694f);
    public static final RgbColor MINT = new RgbColor(0.596f, 1.0f, 0.596f);
    public static final RgbColor MINT_CREAM = new RgbColor(0.961f, 1.0f, 0.98f);
    public static final RgbColor SEA_GREEN = new RgbColor(0.18f, 0.545f, 0.341f);
    public static final RgbColor FOREST_GREEN = new RgbColor(0.133f, 0.545f, 0.133f);
    public static final RgbColor DARK_GREEN = new RgbColor(0.0f, 0.392f, 0.0f);
    public static final RgbColor SPRING_GREEN = new RgbColor(0.0f, 1.0f, 0.498f);
    public static final RgbColor PALE_GREEN = new RgbColor(0.596f, 0.984f, 0.596f);
    public static final RgbColor OLIVE_DRAB = new RgbColor(0.42f, 0.557f, 0.137f);
    public static final RgbColor CHARTREUSE = new RgbColor(0.498f, 1.0f, 0.0f);
    public static final RgbColor LAVENDER = new RgbColor(0.902f, 0.902f, 0.98f);
    public static final RgbColor THISTLE = new RgbColor(0.847f, 0.749f, 0.847f);
    public static final RgbColor PLUM = new RgbColor(0.867f, 0.627f, 0.867f);
    public static final RgbColor ORCHID = new RgbColor(0.855f, 0.439f, 0.839f);
    public static final RgbColor HOT_PINK = new RgbColor(1.0f, 0.412f, 0.706f);
    public static final RgbColor DEEP_PINK = new RgbColor(1.0f, 0.078f, 0.576f);
    public static final RgbColor PALE_VIOLET_RED = new RgbColor(0.859f, 0.439f, 0.576f);
    public static final RgbColor MEDIUM_PURPLE = new RgbColor(0.576f, 0.439f, 0.859f);
    public static final RgbColor DARK_VIOLET = new RgbColor(0.58f, 0.0f, 0.827f);
    public static final RgbColor BLUE_VIOLET = new RgbColor(0.541f, 0.169f, 0.886f);
    public static final RgbColor ROYAL_BLUE = new RgbColor(0.255f, 0.412f, 0.882f);
    public static final RgbColor CORNFLOWER_BLUE = new RgbColor(0.392f, 0.584f, 0.929f);
    public static final RgbColor SKY_BLUE = new RgbColor(0.529f, 0.808f, 0.922f);
    public static final RgbColor LIGHT_BLUE = new RgbColor(0.678f, 0.847f, 0.902f);
    public static final RgbColor POWDER_BLUE = new RgbColor(0.69f, 0.878f, 0.902f);
    public static final RgbColor STEEL_BLUE = new RgbColor(0.275f, 0.51f, 0.706f);
    public static final RgbColor DODGER_BLUE = new RgbColor(0.118f, 0.565f, 1.0f);
    public static final RgbColor DEEP_SKY_BLUE = new RgbColor(0.0f, 0.749f, 1.0f);
    public static final RgbColor TURQUOISE = new RgbColor(0.251f, 0.878f, 0.816f);
    public static final RgbColor AQUAMARINE = new RgbColor(0.498f, 1.0f, 0.831f);
    public static final RgbColor MEDIUM_AQUAMARINE = new RgbColor(0.4f, 0.804f, 0.667f);
    public static final RgbColor CADET_BLUE = new RgbColor(0.373f, 0.62f, 0.627f);
    public static final RgbColor DARK_CYAN = new RgbColor(0.0f, 0.545f, 0.545f);
    public static final RgbColor LIGHT_SEA_GREEN = new RgbColor(0.125f, 0.698f, 0.667f);
    public static final RgbColor MIDNIGHT_BLUE = new RgbColor(0.098f, 0.098f, 0.439f);
    public static final RgbColor SLATE_BLUE = new RgbColor(0.416f, 0.353f, 0.804f);
    public static final RgbColor DARK_SLATE_BLUE = new RgbColor(0.282f, 0.239f, 0.545f);
    public static final RgbColor DARK_SLATE_GRAY = new RgbColor(0.184f, 0.31f, 0.31f);
    public static final RgbColor SLATE_GRAY = new RgbColor(0.439f, 0.502f, 0.565f);
    public static final RgbColor LIGHT_SLATE_GRAY = new RgbColor(0.467f, 0.533f, 0.6f);
    public static final RgbColor DIM_GRAY = new RgbColor(0.412f, 0.412f, 0.412f);
    public static final RgbColor GAINSBORO = new RgbColor(0.863f, 0.863f, 0.863f);
    public static final RgbColor WHITESMOKE = new RgbColor(0.961f, 0.961f, 0.961f);
    public static final RgbColor SNOW = new RgbColor(1.0f, 0.98f, 0.98f);
    public static final RgbColor GHOST_WHITE = new RgbColor(0.973f, 0.973f, 1.0f);
    public static final RgbColor ALICE_BLUE = new RgbColor(0.941f, 0.973f, 1.0f);
    public static final RgbColor FLORAL_WHITE = new RgbColor(1.0f, 0.98f, 0.941f);
    public static final RgbColor OLD_LACE = new RgbColor(0.992f, 0.961f, 0.902f);
    public static final RgbColor ANTIQUE_WHITE = new RgbColor(0.98f, 0.922f, 0.843f);
    public static final RgbColor MOCASSIN = new RgbColor(1.0f, 0.894f, 0.71f);
    public static final RgbColor NAVAJO_WHITE = new RgbColor(1.0f, 0.871f, 0.678f);
    public static final RgbColor BISQUE = new RgbColor(1.0f, 0.894f, 0.769f);
    public static final RgbColor BLANCHED_ALMOND = new RgbColor(1.0f, 0.922f, 0.804f);
    public static final RgbColor PAPAYA_WHIP = new RgbColor(1.0f, 0.937f, 0.835f);
    public static final RgbColor CORNSILK = new RgbColor(1.0f, 0.973f, 0.863f);
    public static final RgbColor LEMON_CHIFFON = new RgbColor(1.0f, 0.98f, 0.804f);
    public static final RgbColor LIGHT_YELLOW = new RgbColor(1.0f, 1.0f, 0.878f);
    public static final RgbColor PALE_GOLDENROD = new RgbColor(0.933f, 0.91f, 0.667f);
    public static final RgbColor DARK_GOLDENROD = new RgbColor(0.722f, 0.525f, 0.043f);
    public static final RgbColor GOLDENROD = new RgbColor(0.855f, 0.647f, 0.125f);
    public static final RgbColor PERU = new RgbColor(0.804f, 0.522f, 0.247f);
    public static final RgbColor SIENNA = new RgbColor(0.627f, 0.322f, 0.176f);
    public static final RgbColor SADDLE_BROWN = new RgbColor(0.545f, 0.271f, 0.075f);
    public static final RgbColor ROSY_BROWN = new RgbColor(0.737f, 0.561f, 0.561f);
    public static final RgbColor INDIAN_RED = new RgbColor(0.804f, 0.361f, 0.361f);
    public static final RgbColor LIGHT_CORAL = new RgbColor(0.941f, 0.502f, 0.502f);
    public static final RgbColor DARK_RED = new RgbColor(0.545f, 0.0f, 0.0f);
    public static final RgbColor TRANSPARENT = new RgbColor(0, 0, 0, 0);

    private float[] components;

    public RgbColor(RgbColor rgbSource) {
        super(rgbSource);
        this.components = rgbSource.components.clone();
    }

    public RgbColor(float[] components) {
        super(components);
    }

    public RgbColor(float r, float g, float b, float a) {
        this(new float[] { r, g, b, a });
    }

    public RgbColor(float r, float g, float b) {
        this(new float[] { r, g, b, 1 });
    }

    @Override
    public float[] getComponents() {
        return components;
    }

    @Override
    public void setComponents(float[] components) {
        this.components = components;
    }

    @Override
    public Color copy() {
        return new RgbColor(components.clone());
    }

    @Override
    public RgbColor toRgb() {
        return this;
    }

    public float r() { return components[0]; }
    public float g() { return components[1]; }
    public float b() { return components[2]; }
    public float a() { return components[3]; }

    @Override
    public String toString() {
        return "RGB:" + Arrays.toString(components);
    }

    @Override
    public void putSelf(RenderingEncoder buf) {
        buf.float4(r(), g(), b(), a());
    }

    @Override
    public RgbColor interpolate(RgbColor target, float t) {
        return null;
    }

    public static Interpolator<RgbColor> INTERPOLATOR = (base, target, potentialInstance, t) -> {
        RgbColor result = potentialInstance;
        if (result == null) {
            result = new RgbColor(0, 0, 0, 0);
        }
        for (int i = 0; i < 4; i++) {
            result.components[i] = Interpolator.FLOAT.interpolate(base.components[i], target.components[i], null, t);
        }
        return result;
    };

    @Override
    public Interpolator<RgbColor> getInterpolator() {
        return INTERPOLATOR;
    }
}
