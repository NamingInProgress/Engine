package com.vke.core.geom.transform;

import org.joml.Matrix4f;

public interface LinearTransformation {
    Matrix4f getMatrix();

    static LinearTransformation identity() {
        return Identity.INSTANCE;
    }
}
