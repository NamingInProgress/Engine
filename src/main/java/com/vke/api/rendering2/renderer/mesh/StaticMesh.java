package com.vke.api.rendering2.renderer.mesh;

import com.vke.api.rendering.abstraction.draw.Drawable;

public interface StaticMesh extends Drawable {
    int key();
    int hashCode();
    boolean equals(Object o);
}
