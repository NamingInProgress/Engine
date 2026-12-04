package com.vke.core.rendering.pbr.deserialize;

import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.api.rendering.pbr.Material;
import com.vke.api.rendering.pbr.MaterialLayer;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.services2.Services;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MaterialDeserializers {

    private static final HashMap<String, MaterialLayerDeserializer<?>> DESERIALIZERS = new HashMap<>();

    static {
        DESERIALIZERS.put("base-material", new BaseMaterialLayerDeserializer());
    }

    public static Material parse(Context ctx, Identifier id, XmlDocument doc) {
        //doc.validate(SCHEMA.assume(ctx, id.toString()));

        XmlNode materialNode = doc.getRoot();
        List<MaterialLayer> layers = new ArrayList<>();
        for (XmlNode value : materialNode.down()) {
            String parent = value.getAttr("parent").asStringOption()
                    .unwrapOrPanic(new IllegalArgumentException("Material layer must have a parent!"));

            MaterialLayerDeserializer<?> deserializer = DESERIALIZERS.get(parent);
            layers.add(deserializer.accept(ctx, value));
        }

        return new Material(ctx.<Renderer>service(Services.RENDERER).renderSystem(), layers);
    }

}
