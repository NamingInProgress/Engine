package com.vke.core.geom.transform;

import org.joml.Matrix4f;

public class Identity implements LinearTransformation {
    public static final Identity INSTANCE = new Identity();

    private static final Matrix4f ID = new Matrix4f();

    private Identity() {}

    @Override
    public Matrix4f getMatrix() {
        return ID;
    }
}
