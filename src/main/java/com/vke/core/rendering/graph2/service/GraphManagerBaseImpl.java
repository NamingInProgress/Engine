package com.vke.core.rendering.graph2.service;

import com.vke.api.event2.EventBus;
import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.parsing.schema.SchemaMismatchException;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.XmlParser;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.Renderer;
import com.vke.api.services2.ScopedServiceImpl;
import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.VKEngine;
import com.vke.core.event.events.rendering.SwapchainEvents;
import com.vke.core.parsing.config.xml.VkeXmlParser;
import com.vke.core.rendering.graph2.RenderGraph;
import com.vke.core.rendering.graph2.TexturePool;
import com.vke.core.rendering.graph2.parse.Graph2Parser;
import com.vke.core.rendering.graph2.parse.RenderPassReconstructor;
import com.vke.core.rendering.graph2.renderpass.RenderPass;
import com.vke.core.services2.Services;
import com.vke.utils.io.FileUtils;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;

public class GraphManagerBaseImpl extends ScopedServiceImpl<GraphManagerScopedImpl> implements GraphManager, EventListener {
    private final HashMap<Identifier, RenderGraph> graphs = new HashMap<>();

    private RenderSystem sys;
    private TexturePool pool;

    public GraphManagerBaseImpl(VKEngine engine) {
        super(Services.GRAPH_MANAGER, engine);
        engine.<EventBus>service(Services.EVENT_BUS).register(this);
    }

    @Override
    public void onInitialize() {
        Renderer renderer = engine.service(Services.RENDERER);
        this.sys = renderer.renderSystem();
        this.pool = new TexturePool(sys);
    }

    @SubscribeEvent
    public void onSwapchainCreated(SwapchainEvents.Created event) {
        rebuildGraphs();
    }

    @SubscribeEvent
    public void onSwapchainRecreated(SwapchainEvents.Recreated event) {
        rebuildGraphs();
    }

    public void queueRebuild(int w, int h) {
        for (RenderGraph g : graphs.values()) {
            g.rebuild(w, h);
        }
    }

    @Override
    public void onRendererAvailable() {
        graphs.values().forEach(RenderGraph::onLoad);
    }

    @Override
    public RenderGraph getGraph(String name) {
        return getGraph(engine.id(name));
    }

    @Override
    public RenderGraph getGraph(Identifier name) {
        var g = this.graphs.get(name);
        if (g == null) {
            engine.throwException(new IllegalStateException("Requested RenderGraph '%s' is null!".formatted(name)), "GetGraph");
        }
        return g;
    }

    @Override
    public void rebuildGraphs() {
        queueRebuild(engine.getWindow().getFbWidth(), engine.getWindow().getFbHeight());
    }

    @Override
    protected GraphManagerScopedImpl createScoped(Context context) {
        return new GraphManagerScopedImpl(context, this);
    }

    @Override
    public List<String> dependencies() {
        return List.of(Services.POST_PROCESS);
    }

    @Override
    public void free() {
        pool.free();
    }

    private static final String RENDER_GRAPH_ROOT = "render-graph";
    private static final String RENDER_PASS_ROOT = "render-pass";

    public void registerGraphs(Context caller, FileIdentifier dir) throws SchemaMismatchException, IOException {
        RenderPassReconstructor globalReconstructor = new RenderPassReconstructor();

        for (FileIdentifier graphXmlFile : dir.walkFiles()) {
            if ("xml".equals(FileUtils.getExtensionLower(graphXmlFile))) {
                caller.getLogger().info("Parsing rendergraph " + graphXmlFile);

                XmlParser parser = new VkeXmlParser();
                parser.setSource(graphXmlFile);
                XmlDocument document = parser.parse(caller);
                XmlNode root = document.getRoot();
                String rootName = root.getName().getPath();
                if (RENDER_GRAPH_ROOT.equals(rootName)) {
                    RenderGraph.Def def = Graph2Parser.parseRenderGraph(caller, document, globalReconstructor);
                    //its fine to create the graph here, because it wont create renderpasses until later when load() is called
                    //so the new reconstructor stays on def and is still updated!
                    RenderGraph graph = new RenderGraph(sys, def, pool);
                    graphs.put(def.name(), graph);
                } else if (RENDER_PASS_ROOT.equals(rootName)) {
                    RenderPass.Def def = Graph2Parser.parseRenderPass(caller, document);
                    globalReconstructor.onRenderPassParsed(def);
                } else {
                    throw new IOException(String.format("Illegal root tag for file '%s': '%s'", graphXmlFile, rootName));
                }
            }
        }
    }
}