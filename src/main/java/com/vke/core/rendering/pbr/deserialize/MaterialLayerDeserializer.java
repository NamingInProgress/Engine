package com.vke.core.rendering.pbr.deserialize;

import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.pbr.MaterialLayer;
import com.vke.core.Context;

import java.io.IOException;

public interface MaterialLayerDeserializer<L extends MaterialLayer> {
    L deserializeLayer(Context context, XmlNode node) throws IOException;
}
