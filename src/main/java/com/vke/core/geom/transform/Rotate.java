package com.vke.core.geom.transform;

import org.joml.Matrix4f;
import org.joml.Quaternionf;

public class Rotate implements LinearTransformation {
    private final Matrix4f mat;

    public Rotate(float z) {
        this.mat = new Matrix4f().rotateZ(z);
    }

    public Rotate(float x, float y, float z) {
        this.mat = new Matrix4f().rotateXYZ(x, y, z);
    }

    public Rotate(Quaternionf quat) {
        this.mat = new Matrix4f().rotate(quat);
    }

    @Override
    public Matrix4f getMatrix() {
        return mat;
    }
}
