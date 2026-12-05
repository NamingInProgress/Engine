package com.vke.core.rendering.pbr.deserialize;

import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.pbr.Material;
import com.vke.api.rendering.pbr.MaterialLayer;
import com.vke.core.Context;
import com.vke.core.parsing.config.utils.XmlUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;

public class MaterialDeserializers {

    private static final HashMap<String, MaterialLayerDeserializer<?>> DESERIALIZERS = new HashMap<>();

    static {
        DESERIALIZERS.put("base-material", new BaseMaterialLayerDeserializer());
    }

    public static Material parse(Context ctx, XmlDocument doc) throws IOException {
        //doc.validate(SCHEMA.assume(ctx, id.toString()));

        XmlNode materialNode = doc.getRoot();
        List<MaterialLayer> layers = new ArrayList<>();
        for (XmlNode value : materialNode.down()) {
            String parent = XmlUtils.expectContent(value, value.getAttr("parent"), "parent").asString();

            MaterialLayerDeserializer<?> deserializer = DESERIALIZERS.get(parent);
            layers.add(deserializer.deserializeLayer(ctx, value));
        }

        return new Material(layers);
    }

}
