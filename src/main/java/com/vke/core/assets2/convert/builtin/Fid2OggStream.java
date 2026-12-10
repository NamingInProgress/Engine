package com.vke.core.assets2.convert.builtin;

import com.vke.api.assets.Protocols;
import com.vke.core.FileIdentifier;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.file.ogg.OggStream;

import java.io.IOException;

public class Fid2OggStream implements AssetConverter {
    @Override
    public String from() {
        return Protocols.FID;
    }

    @Override
    public String to() {
        return Protocols.OGG_STREAM;
    }

    @Override
    public ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException {
        FileIdentifier fid = data.getDataAs();
        return new ResolvedAssetData(to(), new OggStream(fid), data.getAssetMeta());
    }
}
