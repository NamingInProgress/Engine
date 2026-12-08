package com.vke.core.assets2;

import com.vke.api.logger.LogLevel;
import com.vke.api.logger.Logger;
import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.VkeProperties;
import com.vke.core.logger.LoggerFactory;

public class Assets {
    public static Logger LOGGER;
    public static final String BUNDLE_XML_FILE = "bundle.xml";

    public static void setupLogger(Context context) {
        LOGGER = LoggerFactory.get("Asset System");
        if (VkeProperties.assetsSilentLogger(context)) {
            LOGGER.minimumLogLevel(LogLevel.DEBUG);
        } else {
            LOGGER.minimumLogLevel(LogLevel.TRACE);
        }
    }

    public static FileIdentifier getAssetsForNamespace(String namespace) {
        return new FileIdentifier(false, new Identifier(namespace, "assets"), "./assets");
    }
}
