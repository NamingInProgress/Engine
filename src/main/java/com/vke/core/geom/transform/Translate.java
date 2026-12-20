package com.vke.core.geom.transform;

import org.joml.Matrix4f;

public class Translate implements LinearTransformation{
    private final Matrix4f mat;

    public Translate(float x, float y, float z) {
        this.mat = new Matrix4f().translate(x, y, z);
    }

    public Translate(float x, float y) {
        this.mat = new Matrix4f().translate(x, y, 0);
    }

    @Override
    public Matrix4f getMatrix() {
        return mat;
    }
}
