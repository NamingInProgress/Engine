package com.vke.core.assets2.convert.builtin;

import com.vke.api.assets.Protocols;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.api.rendering.abstraction.renderer.pipeline.Pipeline;
import com.vke.api.rendering.vulkan.pipeline.PipelineParser;
import com.vke.api.rendering.vulkan.pipeline.RenderPipelineData;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.convert.AssetConverter;
import com.vke.core.assets2.data.ResolvedAssetData;
import com.vke.core.services2.Services;

import java.io.IOException;

public class Xml2Pipeline implements AssetConverter {
    @Override
    public String from() {
        return Protocols.XML;
    }

    @Override
    public String to() {
        return Protocols.RENDER_PIPELINE;
    }

    @Override
    public ResolvedAssetData convert(AssetContext context, ResolvedAssetData data) throws IOException {
        XmlDocument doc = data.getDataAs();
        RenderPipelineData pipelineData = PipelineParser.parsePipeline(doc, context);
        Renderer renderer = context.service(Services.RENDERER);
        Pipeline pipeline = renderer.getDevice().createRenderPipeline(pipelineData);
        return new ResolvedAssetData(to(), pipeline, data.getAssetMeta());
    }
}
