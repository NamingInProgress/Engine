package com.vke.core.rendering.graph2.renderpass;

import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.core.rendering.graph2.RenderGraph;

public abstract class DataRenderPass extends RenderPass {
    protected final XmlNode dataConfig;

    public DataRenderPass(RenderSystem sys, RenderGraph graph, Def def, XmlNode data) {
        super(sys, graph, def);
        this.dataConfig = data;
    }
}
