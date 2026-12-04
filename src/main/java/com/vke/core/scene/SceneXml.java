package com.vke.core.scene;

import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.XmlParser;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.scene.SceneException;
import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.parsing.config.xml.VkeXmlParser;
import com.vke.utils.io.FileUtils;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class SceneXml {
    public final Identifier name;
    public final Class<?> clazz;
    public final List<Identifier> bundles;
    public final Identifier loadingScene;
    public final Identifier renderGraph;
    public final XmlNode config;

    public SceneXml(FileIdentifier file, Context context) throws SceneException {
        try {
            String filename = FileUtils.getFileNickname(file.toPath());
            this.name = new Identifier(file.getNamespace(), filename);

            XmlParser parser = new VkeXmlParser();
            parser.setSource(file);
            XmlDocument document = parser.parse(context);
            XmlNode sceneTag = document.getRoot();

            this.config = sceneTag.find("config");

            String className = sceneTag.getAttrText("class");
            this.clazz = Class.forName(className, false, getClass().getClassLoader());

            var rgn = sceneTag.getAttr("render-graph").asStringOption().unwrapOrPanic(new IllegalStateException("Could not find render-graph on scene config " + name));
            this.renderGraph = context.id(rgn);

            XmlNode loadingSceneTag = sceneTag.find("loading-scene");
            if (loadingSceneTag != null) {
                String literal = loadingSceneTag.getAttrText("name");
                this.loadingScene = context.id(literal);
            } else {
                this.loadingScene = null;
            }

            XmlNode bundlesTag = sceneTag.find("bundles");
            if (bundlesTag != null) {
                List<XmlNode> bundlesTags = bundlesTag.down();
                this.bundles = new ArrayList<>(bundlesTags.size());
                for (XmlNode bundleTag : bundlesTags) {
                    Identifier bundleName = context.id(bundleTag.getAttrText("name"));
                    this.bundles.add(bundleName);
                }
            } else {
                this.bundles = List.of();
            }
        } catch (IOException | ClassNotFoundException e) {
            throw new SceneException(e);
        }
    }
}
