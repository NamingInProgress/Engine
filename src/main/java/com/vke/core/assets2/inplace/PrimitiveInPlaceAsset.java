package com.vke.core.assets2.inplace;

import com.vke.api.assets.AssetHandle;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;
import com.vke.core.assets2.meta.FullAssetMeta;
import com.vke.core.parsing.config.xml.XmlUtils;
import com.vke.utils.exception.Unreachable;

import java.io.IOException;

final class PrimitiveInPlaceAsset {
    @FunctionalInterface
    interface PrimitiveParser<T> {
        T parse(String value) throws IllegalArgumentException;
    }

    static <T> AssetHandle<?> create(XmlNode node, String namespace, String bundleName, String protocol, String typeLabel, PrimitiveParser<T> parser) throws IOException {
        String name = XmlUtils.expectContent(node, node.getAttr("name"), "attribute name").asString();
        String value = XmlUtils.expectContent(node, node.getContent(), "content").asString();
        try {
            T parsed = parser.parse(value);
            Identifier assetName = new Identifier(namespace, name);
            FullAssetMeta meta = new FullAssetMeta(protocol, bundleName, assetName);
            return new InPlaceAssetHandle<>(parsed, meta);
        } catch (IllegalArgumentException e) {
            throw new Unreachable(XmlUtils.throwExceptionOnNode(node, "Illegal " + typeLabel + " -> " + e.getMessage()));
        }
    }

    static boolean parseStrictBoolean(String raw) {
        if ("true".equalsIgnoreCase(raw)) {
            return true;
        }
        if ("false".equalsIgnoreCase(raw)) {
            return false;
        }
        throw new IllegalArgumentException("Expected 'true' or 'false' but got '" + raw + "'");
    }
}
