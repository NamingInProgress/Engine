package com.vke.core.assets2;

import com.vke.api.logger.Logger;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.logger.LoggerFactory;

import java.nio.file.Path;

public class Assets {
    public static final Logger LOGGER = LoggerFactory.get("Asset System");
    public static final String BUNDLE_XML_FILE = "bundle.xml";


    public static FileIdentifier getAssetsForNamespace(String namespace) {
        return new FileIdentifier(false, new Identifier(namespace, "assets"), "./assets");
    }
}
