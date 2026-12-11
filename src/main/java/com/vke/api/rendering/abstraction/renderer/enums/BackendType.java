package com.vke.api.rendering.abstraction.renderer.enums;

public enum BackendType {
    VULKAN("Vulkan - VKE"),
    OTHER("Other");

    public final String name;

    BackendType(String name) {
        this.name = name;
    }
}
