package com.vke.core.assets2.inplace;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.InPlaceAsset;
import com.vke.api.assets.Protocols;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetContext;
import com.vke.core.color.Color;

import java.io.IOException;

public class VkeInPlaceAssets {
    public static void register(AssetContext context) {
        context.registerInPlaceAsset(Identifier.of("color"), new InPlaceColor());
        context.registerInPlaceAsset(Identifier.of("int"), new InPlaceInt());
        context.registerInPlaceAsset(Identifier.of("float"), new InPlaceFloat());
        context.registerInPlaceAsset(Identifier.of("bool"), new InPlaceBool());
        context.registerInPlaceAsset(Identifier.of("string"), new InPlaceString());
    }

    public static class InPlaceColor implements InPlaceAsset {
        @Override
        public AssetHandle<?> createAssetHandle(AssetContext context, XmlNode node, String namespace, String bundleName) throws IOException {
            return PrimitiveInPlaceAsset.create(node, namespace, bundleName, Protocols.PRIMITIVE_COLOR, "color", value -> Color.parse(context, value));
        }
    }

    public static class InPlaceInt implements InPlaceAsset {
        @Override
        public AssetHandle<?> createAssetHandle(AssetContext context, XmlNode node, String namespace, String bundleName) throws IOException {
            return PrimitiveInPlaceAsset.create(node, namespace, bundleName, Protocols.PRIMITIVE_INT, "int", Integer::parseInt);
        }
    }

    public static class InPlaceFloat implements InPlaceAsset {
        @Override
        public AssetHandle<?> createAssetHandle(AssetContext context, XmlNode node, String namespace, String bundleName) throws IOException {
            return PrimitiveInPlaceAsset.create(node, namespace, bundleName, Protocols.PRIMITIVE_FLOAT, "float", Float::parseFloat);
        }
    }

    public static class InPlaceBool implements InPlaceAsset {
        @Override
        public AssetHandle<?> createAssetHandle(AssetContext context, XmlNode node, String namespace, String bundleName) throws IOException {
            return PrimitiveInPlaceAsset.create(node, namespace, bundleName, Protocols.PRIMITIVE_BOOL, "bool", PrimitiveInPlaceAsset::parseStrictBoolean);
        }
    }

    public static class InPlaceString implements InPlaceAsset {
        @Override
        public AssetHandle<?> createAssetHandle(AssetContext context, XmlNode node, String namespace, String bundleName) throws IOException {
            return PrimitiveInPlaceAsset.create(node, namespace, bundleName, Protocols.PLAIN, "string", value -> value);
        }
    }
}
