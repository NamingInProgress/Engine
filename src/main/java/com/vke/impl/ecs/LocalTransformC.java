package com.vke.impl.ecs;

import com.vke.core.ecs.backend.ComponentRegistry;

public class LocalTransformC extends TransformC {
    public static final int ID = ComponentRegistry.register(LocalTransformC.class);

    public LocalTransformC(int size) {
        //intelliJ doesnt like the ecs plugin dw this exists
        super(size);
    }

    @Override
    public int getId() {
        return ID;
    }
}
