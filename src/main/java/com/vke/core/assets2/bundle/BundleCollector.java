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

public class BundleCollector {
    private final AssetContext context;
    private final AssetManagerBaseImpl baseImpl;

    public BundleCollector(AssetContext context, AssetManagerBaseImpl baseImpl) {
        this.context = context;
        this.baseImpl = baseImpl;
    }

    private FileIdentifier baseFid(String namespace) {
        return new FileIdentifier(false, new Identifier(namespace, "assets"), "./assets");
    }

    public void collectBundles(Scoped<NamespaceBundles> target) throws IOException {
        for (String namespace : context.getEngine().getAllNamespacesStr()) {
            NamespaceBundles bs = target.forNamespace(namespace);
            Bundle global = processBundle("global", namespace, true);
            bs.getGlobal().extend(global);

            FileIdentifier base = baseFid(namespace);
            for (FileIdentifier bundleFid : base.walkDirectories(1)) {
                String bundleName = FileUtils.getFilename(bundleFid);
                Bundle bundle = processBundle(bundleName, namespace);
                bs.insertBundle(bundle);
            }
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
        FileIdentifier xmlFid = fid.extend("bundle.xml");
        if (!xmlFid.existsFile()) {
            throw new IOException("Expected a '" + xmlFid + "', but it doesnt exist!");
        }
        XmlParser parser = new VkeXmlParser();
        parser.setSource(xmlFid);
        XmlDocument doc = parser.parse(context);

        Bundle bundle = new Bundle(new Identifier(namespace, name), baseImpl);
        BundleXML.parseXML(doc, namespace, bundle, context);
        processFiles(bundle, namespace, fid.walkFiles().exclude(xmlFid));
        return bundle;
    }

    private void processFiles(Bundle target, String namespace, Iter<FileIdentifier> files) throws IOException {
        AssetfileExecutor executor = baseImpl.getAssetfile(namespace);
        for (FileIdentifier fid : files) {
            AssetHandle<?> handle = executor.executeToAssetHandle(fid);
            target.insertAsset(handle);
        }
    }
}
