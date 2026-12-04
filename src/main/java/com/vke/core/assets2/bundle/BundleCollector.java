package com.vke.core.assets2.bundle;

import com.vke.api.app.Scoped;
import com.vke.api.assets.AssetHandle;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.XmlParser;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.AssetfileExecutor;
import com.vke.core.assets2.Assets;
import com.vke.core.assets2.service.AssetManagerBaseImpl;
import com.vke.core.parsing.config.xml.VkeXmlParser;
import com.vke.utils.io.FileUtils;
import com.vke.utils.iter.Iter;

import java.io.IOException;
import java.util.List;

public class BundleCollector {
    private final AssetContext context;
    private final AssetManagerBaseImpl baseImpl;

    public BundleCollector(AssetContext context, AssetManagerBaseImpl baseImpl) {
        this.context = context;
        this.baseImpl = baseImpl;
    }

    private FileIdentifier baseFid(String namespace) {
        return Assets.getAssetsForNamespace(namespace);
    }

    public void collectBundles(Scoped<NamespaceBundles> target) throws IOException {
        for (String namespace : context.getEngine().getAllNamespacesStr()) {
            NamespaceBundles bs = target.forNamespace(namespace);
            Bundle global = processBundle("global", namespace, true);
            bs.getGlobal().extend(global);

            FileIdentifier base = baseFid(namespace);
            for (FileIdentifier bundleFid : base.walkDirectories(1)) {
                String bundleName = FileUtils.getFilename(bundleFid);
                if ("global".equals(bundleName)) continue;
                Bundle bundle = processBundle(bundleName, namespace);
                bs.insertBundle(bundle);
            }

            AssetfileExecutor executor = baseImpl.getAssetfile(namespace);
            executor.executeInNamespace((handle, bundleName) -> {
                bs.findBundle(bundleName).insertAsset(handle);
            });
        }
    }

    private Bundle processBundle(String name, String namespace) throws IOException {
        return processBundle(name, namespace, false);
    }

    private Bundle processBundle(String name, String namespace, boolean check) throws IOException {
        FileIdentifier fid = baseFid(namespace).extend(name);
        Assets.LOGGER.debug("Collecting bundle at location %s", fid);
        if (check) {
            if (!fid.existsFile()) {
                throw new IOException("Expected a bundle at location '" + fid + "', but it doesnt exist!");
            }
        }
        Bundle bundle = new Bundle(new Identifier(namespace, name), baseImpl);

        FileIdentifier xmlFid = fid.extend(Assets.BUNDLE_XML_FILE);
        if (!xmlFid.existsFile()) {
            return bundle;
        }
        XmlParser parser = new VkeXmlParser();
        parser.setSource(xmlFid);
        XmlDocument doc = parser.parse(context);

        BundleXML.parseXML(doc, namespace, bundle, context);
        return bundle;
    }
}
