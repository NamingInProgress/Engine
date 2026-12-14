package com.vke.api.rendering2.renderer.textures;

import com.vke.api.rendering.abstraction.renderer.enums.CompareOp;
import com.vke.api.rendering.abstraction.renderer.enums.Filter;
import com.vke.api.rendering.abstraction.renderer.enums.SamplerAddressMode;
import com.vke.utils.io.Disposable;

public interface Sampler extends Disposable {

    record SamplerDesc(Filter magFilter, Filter minFilter, CompareOp compareOp,
                       SamplerAddressMode U, SamplerAddressMode V, SamplerAddressMode W, Filter mipmapFilter) {
        public SamplerDesc(Filter magFilter, Filter minFilter) {
            this(magFilter, minFilter, null, SamplerAddressMode.CLAMP_TO_EDGE, SamplerAddressMode.CLAMP_TO_EDGE, SamplerAddressMode.CLAMP_TO_EDGE, null);
        }
    }

    long getHandle();

}
