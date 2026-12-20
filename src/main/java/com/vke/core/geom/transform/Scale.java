package com.vke.core.geom.transform;

import org.joml.Matrix4f;

public class Scale implements LinearTransformation{
    private final Matrix4f mat;

    public Scale(float scale) {
        this.mat = new Matrix4f().scale(scale);
    }

    public Scale(float x, float y, float z) {
        this.mat = new Matrix4f().scale(x, y, z);
    }

    @Override
    public Matrix4f getMatrix() {
        return mat;
    }
}
