package com.vke.core.rendering.post.service;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.LazyAssetHandle;
import com.vke.api.assets.r.R;
import com.vke.api.parsing.schema.XmlSchema;
import com.vke.api.parsing.schema.SchemaMismatchException;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.XmlParser;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.abstraction.renderer.RenderSystem;
import com.vke.api.rendering.abstraction.renderer.pipeline.RenderPipeline;
import com.vke.api.services2.ScopedServiceImpl;
import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.VKEngine;
import com.vke.core.parsing.config.xml.VkeXmlParser;
import com.vke.core.rendering.graph2.renderpass.RenderPass;
import com.vke.core.rendering.post.PostEffectProvider;
import com.vke.core.rendering.post.PostProcessEffect;
import com.vke.core.rendering.post.SimplePostProcessEffect;
import com.vke.core.services2.Services;
import com.vke.utils.exception.Unreachable;

import java.io.IOException;
import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.util.HashMap;
import java.util.List;

public class PostProcessManagerBaseImpl extends ScopedServiceImpl<PostProcessManagerScopedImpl> implements PostProcessManager {
    private final HashMap<Identifier, PostEffectProvider> providers;
    private static final LazyAssetHandle<XmlSchema> SCHEMA = R.schemas.get("post-stages.vks");

    public PostProcessManagerBaseImpl(VKEngine engine) {
        super(Services.POST_PROCESS, engine);
        this.providers = new HashMap<>();
    }

    @Override
    protected PostProcessManagerScopedImpl createScoped(Context context) {
        return new PostProcessManagerScopedImpl(context, this);
    }

    @Override
    protected void onInitialize() {

    }

    @SuppressWarnings("unchecked")
    void registerStages(Context caller, FileIdentifier xmlFile) {
        if (!xmlFile.existsFile()) return;

        try {
            XmlParser parser = new VkeXmlParser();
            parser.setSource(xmlFile);
            XmlDocument doc = parser.parse(caller);
            //doc.validate(SCHEMA.assume(engine));

            XmlNode stagesNode = doc.getRoot();
            for (XmlNode stageNode : stagesNode.down()) {
                String name = stageNode.getAttrText("name");
                Identifier identifier = caller.id(name);

                if ("simple-stage".equals(stageNode.getName().getPath())) {
                    String pipelineName = stageNode.getAttrText("pipeline");
                    Identifier pipelineIdent = caller.id(pipelineName);
                    //todo: handle uniforms
                    AssetHandle<RenderPipeline> pipelineHandle = R.pipelines.get(pipelineIdent);

                    class SimpleProvider implements PostEffectProvider {
                        @Override
                        public PostProcessEffect buildEffect(RenderSystem sys, RenderPass renderPass) {
                            return new SimplePostProcessEffect(identifier, sys, renderPass, pipelineHandle);
                        }
                    }

                    providers.put(identifier, new SimpleProvider());
                    //here i need to create instance
                } else if ("custom-stage".equals(stageNode.getName().getPath())) {
                    String clasName = stageNode.getAttrText("class");
                    Class<? extends PostProcessEffect> effectClass = (Class<? extends PostProcessEffect>) Class.forName(clasName);
                    Constructor<? extends PostProcessEffect> constructor = effectClass.getDeclaredConstructor(Identifier.class, RenderSystem.class, RenderPass.class);

                    class CustomProvider implements PostEffectProvider {
                        @Override
                        public PostProcessEffect buildEffect(RenderSystem sys, RenderPass renderPass) {
                            try {
                                return constructor.newInstance(identifier, sys, renderPass);
                            } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                                engine.throwException(e, "Making new custom post effect: " + identifier);
                                throw new Unreachable();
                            }
                        }
                    }

                    providers.put(identifier, new CustomProvider());
                }
            }

        } catch (Exception e) {
            engine.throwException(e, "PostProcessManager#registerStages");
        }
    }

    @Override
    public PostEffectProvider getEffect(Identifier name) {
        return providers.get(name);
    }

    @Override
    public PostEffectProvider getEffect(String name) {
        return getEffect(engine.id(name));
    }

    @Override
    public List<String> dependencies() {
        return List.of();
    }

    @Override
    public void free() {

    }
}
