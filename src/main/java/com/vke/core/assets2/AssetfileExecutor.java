package com.vke.core.assets2;

import com.vke.api.assets.AssetHandle;
import com.vke.core.FileIdentifier;
import com.vke.core.assets2.assetfile.Assetfile;
import com.vke.core.assets2.assetfile.AssetfileParser;

import java.io.IOException;
import java.nio.file.Path;

public class AssetfileExecutor {
    private final String namespace;
    private final AssetContext context;
    private final Assetfile assetfile;

    public AssetfileExecutor(String namespace, AssetContext context) throws IOException {
        this.namespace = namespace;
        this.context = context;
        AssetfileParser parser = new AssetfileParser();
        this.assetfile = parser.parse(context);
    }

    public AssetHandle<?> executeToAssetHandle(FileIdentifier fid) throws IOException {
        Path relativePath = fid.toPath();
        Path absolutePath = relativePath.toAbsolutePath();

        return null;
    }
}
