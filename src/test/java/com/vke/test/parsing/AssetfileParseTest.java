package com.vke.test.parsing;

import com.vke.core.Identifier;
import com.vke.core.assets2.assetfile.Assetfile;
import com.vke.core.assets2.assetfile.AssetfileParser;

import java.io.FileReader;
import java.io.IOException;

public class AssetfileParseTest {
    static void main() throws IOException {
        AssetfileParser parser = new AssetfileParser();
        parser.setSource(new FileReader("assets2/vke/Assetfile"), Identifier.of("assets2/vke/Assetfile"));
        Assetfile file = parser.parse(null);
    }
}
