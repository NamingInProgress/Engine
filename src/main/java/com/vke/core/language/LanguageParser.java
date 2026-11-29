package com.vke.core.language;

import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.utils.io.SegmentedPath;

import java.io.IOException;
import java.util.IllformedLocaleException;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class LanguageParser {
    public static Language parseFromXml(XmlDocument document) throws IOException {
        XmlNode root = document.getRoot();
        String langCode = root.getAttrText("lang");
        Locale locale;
        try {
            locale = new Locale.Builder()
                    .setLanguage(langCode)
                    .build();
        } catch (IllformedLocaleException e) {
            String error = String.format("Illegal langcode '%s' in language '%s' -> %s%n%s", langCode, document.getAssetName(), e.getMessage(), root.describePositionInDoc());
            throw new IOException(error);
        }

        Language language = new Language(locale);
        handleLayer(root, language, "");
        return language;
    }

    private static void handleLayer(XmlNode node, Language language, String path) {
        for (XmlNode child : node.down()) {
            String name = child.getName().getPath();
            String fqn = path.isEmpty() ? name : path + "." + name;
            if (child.getContent().has()) {
                String content = child.getContentText();
                language.setItem(new SegmentedPath(fqn), content);
            } else {
                handleLayer(child, language, fqn);
            }
        }
    }
}
