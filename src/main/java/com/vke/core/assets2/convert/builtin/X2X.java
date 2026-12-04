package com.vke.core.assets2.convert.builtin;

import com.vke.api.assets.Protocols;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.ResolvedAssetData;

import java.io.IOException;

public class X2X implements AssetConverter {
    @Override
    public String from() {
        return Protocols.ANY;
    }

    @Override
    public String to() {
        return Protocols.ANY;
    }

    @Override
    public ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException {
        return data;
    }
}
