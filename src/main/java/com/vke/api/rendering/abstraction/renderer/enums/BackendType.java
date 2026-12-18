package com.vke.api.rendering.abstraction.renderer.enums;

public enum BackendType {
    Vulkan("Vulkan - VKE"),
    OpenGL("OpenGL"),
    OpenGLES("OpenGLES"),
    Other("Other");

    public final String name;

    BackendType(String name) {
        this.name = name;
    }
}