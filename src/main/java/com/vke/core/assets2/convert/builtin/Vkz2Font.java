package com.vke.core.assets2.convert.builtin;

import com.carrotsearch.hppc.ObjectArrayList;
import com.vke.api.assets.Protocols;
import com.vke.api.font.Font;
import com.vke.api.font.FontFaceImpl;
import com.vke.api.vkz.VkzArchive;
import com.vke.api.vkz.VkzFileHandle;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.font.ttf.TTFFont;
import com.vke.utils.iter.Iter;

import java.io.IOException;
import java.io.InputStream;

public class Vkz2Font implements AssetConverter {
    @Override
    public String from() {
        return Protocols.VKZ;
    }

    @Override
    public String to() {
        return Protocols.FONT;
    }

    @Override
    public ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException {
        VkzArchive open = data.getDataAs();

        Iter<VkzFileHandle> iter = open.iterateFiles();

        ObjectArrayList<Font> fonts = new ObjectArrayList<>();
        for (VkzFileHandle vkzFileHandle : iter) {
            InputStream stream = vkzFileHandle.getInputStream();
            TTFFont font = new TTFFont(stream);
            stream.close();
            fonts.add(font);
        }

        return new ResolvedAssetData(to(), new FontFaceImpl(fonts.toArray(Font.class)), data.getAssetMeta());
    }
}
