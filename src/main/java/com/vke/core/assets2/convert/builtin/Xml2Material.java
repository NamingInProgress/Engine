package com.vke.core.assets2.convert.builtin;

import com.vke.api.assets.Protocols;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.rendering.pbr.Material;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.rendering.pbr.deserialize.MaterialDeserializers;

import java.io.IOException;

public class Xml2Material implements AssetConverter {
    @Override
    public String from() {
        return Protocols.XML;
    }

    @Override
    public String to() {
        return Protocols.MATERIAL;
    }

    @Override
    public ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException {
        XmlDocument doc = data.getDataAs();
        Material mat = MaterialDeserializers.parse(context, doc.getAssetName(), doc);
        return new ResolvedAssetData(to(), mat, data.getAssetMeta());
    }
}
