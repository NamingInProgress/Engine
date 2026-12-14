package com.vke.api.rendering2.renderer.data;

import com.vke.api.rendering.abstraction.renderer.pipeline.resource.buf.FieldArrayResource;
import com.vke.api.rendering.pbr.Material;

/**
 * Manages the currently registered materials on the GPU.<br><br>
 * The removeMaterial function MUST wait for at least framesInFlight time before removing the material from the GPU,
 * to make sure the renderer is done with using it.
 */
public interface MaterialManager {
    int registerMaterial(Material mat);
    int material(Material mat);
    void removeMaterial(Material mat);

    void upload(FieldArrayResource ssbo);

    boolean isDirty();
    void setDirty(boolean dirty);
}
