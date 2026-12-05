package com.vke.core.assets2.assetfile.stage.builtin;

import com.vke.api.assets.AssetMeta;
import com.vke.api.assets.Protocols;
import com.vke.api.rendering.abstraction.renderer.RenderDevice;
import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.api.rendering.abstraction.renderer.enums.ShaderType;
import com.vke.api.rendering.abstraction.renderer.shader.Shader;
import com.vke.core.FileIdentifier;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.core.assets2.assetfile.stage.AssetTransformer;
import com.vke.core.assets2.assetfile.stage.AssetTransformingStage;
import com.vke.core.assets2.data.AssetData;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.assets2.data.UnresolvedAssetData;
import com.vke.core.services2.Services;
import com.vke.utils.StringUtils;

import java.io.IOException;

public class Mksh implements AssetTransformingStage {
    @Override
    public AssetTransformer produceTransformer(AssetCandCtx ctx, AssetContext context, Value value) throws IOException {
        StringType.Value shTyVal = StringType.I.convertFromValue(value, ctx, context);
        try {
            ShaderType type = ShaderType.valueOf(shTyVal.value().toUpperCase());
            return new Transformer(context, type);
        } catch (IllegalArgumentException e) {
            String options = StringUtils.joinNiceLanguage(ShaderType.values(), false);
            String error = value.getCursorState().createExceptionMessage("Illegal shader type, you have to use " + options);
            throw new IOException(error);
        }
    }

    private record Transformer(AssetContext context, ShaderType shaderType) implements AssetTransformer {
        @Override
        public AssetData transform(AssetData data) throws IOException {
            return switch (data) {
                case ResolvedAssetData res -> res;
                case UnresolvedAssetData(_, FileIdentifier fid, AssetMeta meta) -> {
                    System.err.println("MAKING SHADER " + fid);
                    Renderer renderer = context.service(Services.RENDERER);
                    RenderDevice device = renderer.getDevice();
                    Shader shader = device.createShader(fid, shaderType);
                    yield new ResolvedAssetData(Protocols.SHADER, shader, meta);
                }
            };
        }
    }
}
