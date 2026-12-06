package com.vke.core.rendering.pbr.deserialize;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.r.R;
import com.vke.api.parsing.xml.node.XmlContent;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.api.rendering.pbr.BaseLayer;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.color.Color;
import com.vke.core.color.RgbColor;
import com.vke.core.parsing.config.utils.XmlUtils;
import com.vke.utils.Utils;
import com.vke.utils.exception.Unreachable;
import com.vke.utils.iter.helpers.option.None;
import com.vke.utils.iter.helpers.option.Option;
import com.vke.utils.iter.helpers.option.Some;

import java.io.IOException;

public class BaseMaterialLayerDeserializer implements MaterialLayerDeserializer<BaseLayer> {
    private static AssetHandle<Texture> optionalTexture(XmlNode node, String fieldName, AssetHandle<Texture> defaultHandle) throws IOException {
        XmlNode field = node.find(fieldName);
        if (field == null) {
            return defaultHandle;
        }
        XmlContent content = XmlUtils.expectContent(field, field.getContent(), "a texture as the node content");
        Identifier texName = Identifier.of(content.asString());
        return R.textures.get(texName);
    }

    private static float floatOrIdentity(XmlNode node, String name) throws IOException {
        XmlNode other = node.find(name);
        if (other == null) return 1;
        XmlContent content = other.getContent();
        Option<Option<Float>> opts = content.map(s -> Option.useIfNotFaulty(() -> Float.parseFloat(s)));
        switch (opts) {
            case Some(Some(Float val)) -> {
                return val;
            }
            case Some(None<?>()) -> {
                String error = "When providing a float for '" + name + "', it must be valid. yours isnt -> " + content.asString();
                throw new Unreachable(XmlUtils.throwExceptionOnNode(node, error));
            }
            case None<?>() -> {
                return 1.0f;
            }
        }
    }

    @Override
    public BaseLayer deserializeLayer(Context context, XmlNode node) throws IOException {
        RgbColor color = XmlUtils.optionalField(node, "base-albedo", s -> Option.useIfNotFaulty(() -> Color.parse(context, s).toRgb()), Utils.arr("A valid color")).unwrapOrIdentity();

        var albedo = optionalTexture(node, "albedo", BaseLayer.ALBEDO);
        var normal = optionalTexture(node, "normal", BaseLayer.NORMAL);
        var m = optionalTexture(node, "metallic", BaseLayer.METALLIC_ROUGHNESS);
        var r = optionalTexture(node, "roughness", BaseLayer.METALLIC_ROUGHNESS);
        var oc = optionalTexture(node, "occlusion", BaseLayer.OCCLUSION);
        var emissive = optionalTexture(node, "emissive", BaseLayer.EMISSIVE);
        var specular = optionalTexture(node, "specular", BaseLayer.SPECULAR);

        float normalScale = floatOrIdentity(node, "normal-scale");
        float metallic = floatOrIdentity(node, "metallic-scale");
        float roughness = floatOrIdentity(node, "roughness-scale");
        float occlusion = floatOrIdentity(node, "occlusion-scale");
        float emissiveScale = floatOrIdentity(node, "emissive-scale");
        float specularScale = floatOrIdentity(node, "specular-scale");

        RgbColor emissiveColor = XmlUtils.optionalField(node, "emissive-color", s -> Option.useIfNotFaulty(() -> Color.parse(context, s).toRgb()), Utils.arr("A valid color")).unwrapOrIdentity();

        return new BaseLayer(color, albedo, normal, m, r, oc, emissive, specular, normalScale, metallic, roughness, occlusion, emissiveColor, emissiveScale, specularScale);
    }
}
