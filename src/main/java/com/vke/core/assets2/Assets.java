package com.vke.core.assets2;

import com.vke.api.logger.LogLevel;
import com.vke.api.logger.Logger;
import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.logger.ConsoleOutput;
import com.vke.core.logger.LoggerConfig;
import com.vke.core.logger.LoggerFactory;
import com.vke.utils.types.StaticFinal;

import java.nio.file.Path;
import java.util.List;

public class Assets {
    public static Logger LOGGER;
    public static final String BUNDLE_XML_FILE = "bundle.xml";

    public static void setupLogger(Context context) {
        LOGGER = LoggerFactory.get("Asset System");
        String s = context.getProperty("vke:assets-trace-logger");
        if (s != null) {
            LOGGER.minimumLogLevel(LogLevel.TRACE);
        } else {
            LOGGER.minimumLogLevel(LogLevel.DEBUG);
        }
    }

    public static FileIdentifier getAssetsForNamespace(String namespace) {
        return new FileIdentifier(false, new Identifier(namespace, "assets"), "./assets");
    }
}
