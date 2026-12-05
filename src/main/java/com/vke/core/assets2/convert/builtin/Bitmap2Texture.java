package com.vke.core.assets2.convert.builtin;

import com.vke.api.assets.AssetMeta;
import com.vke.api.assets.ConfiguredAssetMeta;
import com.vke.api.assets.Protocols;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.abstraction.renderer.data.Texture;
import com.vke.api.rendering.abstraction.renderer.enums.texture.*;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.image.Bitmap;
import com.vke.core.parsing.config.utils.XmlUtils;
import com.vke.core.services2.Services;
import com.vke.utils.iter.helpers.option.Option;

import java.io.IOException;

public class Bitmap2Texture implements AssetConverter {

    @Override
    public String from() {
        return Protocols.BITMAP;
    }

    @Override
    public String to() {
        return Protocols.TEXTURE;
    }


    @Override
    public ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException {
        AssetMeta assetMeta = data.getAssetMeta();
        XmlNode meta = assetMeta instanceof ConfiguredAssetMeta cmeta ? cmeta.getConfiguration() : XmlUtils.emptyNode();
        Bitmap bitmap = data.getDataAs();

        Format format = Format.valueOfOption(meta.find("format").getContent().asStringOption().unwrapOrDefault()).unwrapOr(Format.RGBA8_SRGB);
        SampleCount sampleCount = SampleCount.valueOfOption(meta.find("sample-count").getContent().asStringOption().unwrapOrDefault()).unwrapOr(SampleCount.X1);
        ImageTiling tiling = ImageTiling.valueOfOption(meta.find("image-tiling").getContent().asStringOption().unwrapOrDefault()).unwrapOr(ImageTiling.OPTIMAL);
        boolean generateMips = meta.find("generate-mips").getContent().asBooleanOption().unwrapOrDefault();
        int mipLevels = meta.find("mip-levels").getContent().asIntOption().unwrapOrIdentity();

        ImageUsage usage = new ImageUsage();
        Option<String> usageOption = meta.find("usage").getContent().asStringOption();

        if (usageOption.isSome()) {
            for (String part : usageOption.unwrap().split(";")) {
                usage.or(ImageUsage.Bits.valueOf(part));
            }
        } else {
            usage.or(ImageUsage.Bits.SAMPLED_BIT, ImageUsage.Bits.TRANSFER_SRC_BIT, ImageUsage.Bits.TRANSFER_DST_BIT);
        }

        if (generateMips && mipLevels <= 0) {
            throw new IllegalStateException("If a texture turns on generate-mips, mip-count must be greater than 0!");
        }

        Texture.TextureDescriptorBuilder builder = Texture.TextureDesc.builder()
                .width(bitmap.width())
                .height(bitmap.height())
                .format(format)
                .sampleCount(sampleCount)
                .tiling(tiling)
                .generateMips(generateMips)
                .mipLevels(mipLevels)
                .usage(usage)
                .type(TextureType.TEX_2D);

        Texture texture = bitmap.createTexture2D(context.service(Services.RENDERER), builder);
        return new ResolvedAssetData(Protocols.TEXTURE, texture, assetMeta);
    }

}
