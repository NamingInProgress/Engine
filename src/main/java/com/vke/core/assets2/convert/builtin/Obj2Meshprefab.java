package com.vke.core.assets2.convert.builtin;

import com.vke.api.assets.Protocols;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.file.obj.ObjFile;

import java.io.IOException;

public class Obj2Meshprefab implements AssetConverter {
    @Override
    public String from() {
        return Protocols.OBJ;
    }

    @Override
    public String to() {
        return Protocols.MESHPREFAB;
    }

    @Override
    public ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException {
        ObjFile obj = data.getDataAs();
        return new ResolvedAssetData(to(), obj.toMeshPrefab(), data.getAssetMeta());
    }
}
