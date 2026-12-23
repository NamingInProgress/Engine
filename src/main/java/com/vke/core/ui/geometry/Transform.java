package com.vke.core.ui.geometry;

import com.vke.core.geom.transform.LinearTransformation;
import org.joml.Matrix4f;
import org.joml.Matrix4fc;

public class Transform implements LinearTransformation {
    private static final Matrix4f IDENTITY_MATRIX = new Matrix4f();
    public static final Transform IDENTITY = new Transform();

    private final Matrix4f matrix;

    public Transform(Matrix4f matrix) {
        this.matrix = matrix;
    }

    public Transform() {
        this(IDENTITY_MATRIX);
    }

    public void transform(LinearTransformation t) {
        matrix.mul(t.getMatrix());
    }

    public void setMatrix(Matrix4fc mat) {
        matrix.set(mat);
    }

    @Override
    public Matrix4f getMatrix() {
        return matrix;
    }

    public Transform copy() {
        return new Transform(new Matrix4f(matrix));
    }
}
