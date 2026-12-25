package com.vke.demo.test2d;

import com.vke.Main;
import com.vke.api.assets.r.R;
import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.api.scene.Scene;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.rendering.graph2.GraphContext;
import com.vke.core.services2.Services;
import com.vke.utils.Utils;

public class Test2DScene extends Scene {
    private Texture texture;

    public Test2DScene(Identifier name, Context context) {
        super(name, context);
    }

    @Override
    public void onLoad() throws Exception {
        Main.STOPWATCH.stop();
        System.out.println("Loaded all the assets in " + Main.STOPWATCH.getMillis() + "ms");
        try {
            if (Utils.FALSE) {
                this.texture = R.textures.get("vke:cubemaps/thisisgoodcode.exr").acquire(context);
            } else {
//                this.texture = R.textures.get("vke:png.png").acquire(context);
                this.texture = R.textures.get("vke:cubemaps/hdr.hdr").acquire(context);
            }

            Renderer renderer = context.service(Services.RENDERER);
            renderer.renderSystem().textureManager().registerTexture(texture);

        } catch (Exception e) {
            throw new RuntimeException(e);
        }
    }

    @Override
    public void onPrepareRendering(GraphContext context) {
        super.onPrepareRendering(context);
        context.put("texture", texture);
    }

    @Override
    public void free() {

    }
}
