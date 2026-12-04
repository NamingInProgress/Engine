package com.vke.core.assets2.bundle;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.InPlaceAsset;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetContext;
import com.vke.core.parsing.config.utils.XmlUtils;

import java.io.IOException;

public class BundleXML {
    public static void parseXML(XmlDocument doc, String namespace, Bundle target, AssetContext context) throws IOException {
        XmlNode root = doc.getRoot();
        for (XmlNode inPlaceAssetNode : root.down()) {
            Identifier type = XmlNode.ensureNamespace(inPlaceAssetNode.getName(), namespace);
            InPlaceAsset inPlaceAsset = context.resolveInPlaceAsset(type);
            if (inPlaceAsset == null) {
                XmlUtils.throwExceptionOnNode(inPlaceAssetNode, "InPlaceAsset '" + type + "' is not known!");
            }
            AssetHandle<?> assetHandle = inPlaceAsset.createAssetHandle(context, inPlaceAssetNode, namespace, target.getBundleName().getPath());
            target.insertAsset(assetHandle);
        }
    }
}
