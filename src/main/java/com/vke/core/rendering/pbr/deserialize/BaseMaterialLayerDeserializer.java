package com.vke.core.rendering.pbr.deserialize;

import com.vke.api.assets.r.R;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.pbr.BaseLayer;
import com.vke.core.Context;
import com.vke.core.color.Color;
import com.vke.core.color.RgbColor;

public class BaseMaterialLayerDeserializer extends MaterialLayerDeserializer<BaseLayer> {

    @Override
    public BaseLayer accept(Context context, XmlNode node) {
        RgbColor color = node.find("base-albedo").getContent().map(c -> Color.parse(context, c).toRgb()).unwrapOrIdentity();
        var albedo = node.find("albedo").getContent().map(R.textures::get).unwrapOr(BaseLayer.ALBEDO);
        var normal = node.find("normal").getContent().map(R.textures::get).unwrapOr(BaseLayer.NORMAL);
        var mr = node.find("metallic-roughness").getContent().map(R.textures::get).unwrapOr(BaseLayer.METALLIC_ROUGHNESS);
        var oc = node.find("occlusion").getContent().map(R.textures::get).unwrapOr(BaseLayer.OCCLUSION);
        var emissive = node.find("emissive").getContent().map(R.textures::get).unwrapOr(BaseLayer.EMISSIVE);
        var specular = node.find("specular").getContent().map(R.textures::get).unwrapOr(BaseLayer.SPECULAR);

        float normalScale = node.find("normal-scale").getContent().asFloatOption().unwrapOrIdentity();
        float metallic = node.find("metallic-scale").getContent().asFloatOption().unwrapOrIdentity();
        float roughness = node.find("roughness-scale").getContent().asFloatOption().unwrapOrIdentity();
        float occlusion = node.find("occlusion-scale").getContent().asFloatOption().unwrapOrIdentity();
        RgbColor emissiveColor = node.find("emissive-color").getContent().map(c -> Color.parse(context, c).toRgb()).unwrapOrIdentity();
        float emissiveScale = node.find("emissive-scale").getContent().asFloatOption().unwrapOrIdentity();
        float specularScale = node.find("specular-scale").getContent().asFloatOption().unwrapOrIdentity();

        return new BaseLayer(color, albedo, normal, mr, oc, emissive, specular,
                normalScale, metallic, roughness, occlusion, emissiveColor, emissiveScale, specularScale);
    }
}
