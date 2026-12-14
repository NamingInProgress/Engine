package com.vke.api.rendering2.renderer;

import com.vke.api.rendering.vulkan.pipeline.BaseType;
import com.vke.utils.iter.helpers.option.Option;

public enum Format {

    UNDEFINED,

    // 8 bit normalized
    R8,
    RG8,
    RGB8,
    RGBA8,

    // sRGB variants
    R8_SRGB,
    RG8_SRGB,
    RGB8_SRGB,
    RGBA8_SRGB,

    // Native Swapchain Formats
    BGRA8,
    BGRA8_SRGB,

    // Floating point formats
    R16F,
    RG16F,
    RGB16F,
    RGBA16F,

    R32F,
    RG32F,
    RGB32F,
    RGBA32F,

    R64F,
    RG64F,
    RGB64F,
    RGBA64F,

    // UINT
    R8UI,
    RG8UI,
    RGB8UI,
    RGBA8UI,

    R16UI,
    RG16UI,
    RGB16UI,
    RGBA16UI,

    R32UI,
    RG32UI,
    RGB32UI,
    RGBA32UI,

    R64UI,
    RG64UI,
    RGB64UI,
    RGBA64UI,

    // INT
    R8I,
    RG8I,
    RGB8I,
    RGBA8I,

    R16I,
    RG16I,
    RGB16I,
    RGBA16I,

    R32I,
    RG32I,
    RGB32I,
    RGBA32I,

    R64I,
    RG64I,
    RGB64I,
    RGBA64I,

    // DEPTH & STENCIL
    DEPTH16,
    DEPTH32F,

    DEPTH24_STENCIL8,
    DEPTH32F_STENCIL8,

    STENCIL8;

    public static Option<Format> valueOfOption(String name) {
        return Option.useIfNotFaulty(() -> Format.valueOf(name));
    }

    public boolean isDepth() {
        return this == DEPTH16 || this == DEPTH32F || this == DEPTH24_STENCIL8 || this == DEPTH32F_STENCIL8;
    }

    public boolean isStencil() {
        return this == STENCIL8 || this == DEPTH24_STENCIL8 || this == DEPTH32F_STENCIL8;
    }

    public static Format fromBaseType(BaseType type, int size) {
        return switch (type) {
            // --- FLOAT ---
            case F16 -> switch (size) {
                case 1 -> Format.R16F;
                case 2 -> Format.RG16F;
                case 3 -> Format.RGB16F;
                case 4 -> Format.RGBA16F;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };
            case F32 -> switch (size) {
                case 1 -> Format.R32F;
                case 2 -> Format.RG32F;
                case 3 -> Format.RGB32F;
                case 4 -> Format.RGBA32F;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };
            case F64 -> switch (size) {
                case 1 -> Format.R64F;
                case 2 -> Format.RG64F;
                case 3 -> Format.RGB64F;
                case 4 -> Format.RGBA64F;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };

            // --- SIGNED INT ---
            case I8 -> switch (size) {
                case 1 -> Format.R8I;
                case 2 -> Format.RG8I;
                case 3 -> Format.RGB8I;
                case 4 -> Format.RGBA8I;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };
            case I16 -> switch (size) {
                case 1 -> Format.R16I;
                case 2 -> Format.RG16I;
                case 3 -> Format.RGB16I;
                case 4 -> Format.RGBA16I;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };
            case I32 -> switch (size) {
                case 1 -> Format.R32I;
                case 2 -> Format.RG32I;
                case 3 -> Format.RGB32I;
                case 4 -> Format.RGBA32I;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };
            case I64 -> switch (size) {
                case 1 -> Format.R64I;
                case 2 -> Format.RG64I;
                case 3 -> Format.RGB64I;
                case 4 -> Format.RGBA64I;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };

            // --- UNSIGNED INT ---
            case U8 -> switch (size) {
                case 1 -> Format.R8UI;
                case 2 -> Format.RG8UI;
                case 3 -> Format.RGB8UI;
                case 4 -> Format.RGBA8UI;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };
            case U16 -> switch (size) {
                case 1 -> Format.R16UI;
                case 2 -> Format.RG16UI;
                case 3 -> Format.RGB16UI;
                case 4 -> Format.RGBA16UI;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };
            case U32 -> switch (size) {
                case 1 -> Format.R32UI;
                case 2 -> Format.RG32UI;
                case 3 -> Format.RGB32UI;
                case 4 -> Format.RGBA32UI;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };
            case U64 -> switch (size) {
                case 1 -> Format.R64UI;
                case 2 -> Format.RG64UI;
                case 3 -> Format.RGB64UI;
                case 4 -> Format.RGBA64UI;
                default -> throw new IllegalStateException("Vertex Attribute size " + size + " is invalid");
            };
            default -> throw new IllegalStateException("Vertex Attribute of base type " + type + " is invalid!");
        };
    }

}
