package com.vke.core.rendering.graph2.parse;

import com.vke.api.assets.LazyAssetHandle;
import com.vke.api.assets.r.R;
import com.vke.api.parsing.schema.XmlSchema;
import com.vke.api.parsing.schema.SchemaMismatchException;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.abstraction.renderer.enums.texture.Format;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.parsing.config.utils.XmlUtils;
import com.vke.core.rendering.graph2.RenderGraph;
import com.vke.impl.rendering.pass.ImageToScreenRenderPass;
import com.vke.core.rendering.graph2.renderpass.RenderPass;
import com.vke.utils.io.SegmentedPath;

import java.util.List;

public class Graph2Parser {
    private static final LazyAssetHandle<XmlSchema> RENDER_PASS_SCHEMA = R.schemas.get("render-pass.vks");
    private static final LazyAssetHandle<XmlSchema> RENDER_GRAPH_SCHEMA = R.schemas.get("render-graph.vks");

    public static RenderPass.Def parseRenderPass(Context context, XmlDocument document) throws SchemaMismatchException {
        XmlNode node = document.getRoot();
        //document.validate(RENDER_PASS_SCHEMA.assume(context));

        return parseRenderPass0(context, node, 0);
    }

    private static RenderPass.Def parseRenderPass0(Context context, XmlNode node, int order) {
        String name = node.getAttrText("name");
        String parent = node.getAttr("parent").asStringOption().unwrapOrNull();
        if (name.equals(RenderPass.IMAGE_TO_SCREEN_KEY)) {
            throw new IllegalArgumentException("RenderPasses cant have the name '" + name + "'! This is a reserved name. Please use the <image-to-screen source=\"...\"/> shortcut instead.");
        }

        Identifier nameIdent = context.id(name);
        Identifier parentIdent = null;
        if (parent != null) {
            parentIdent = context.id(parent);
        }

        XmlNode inputsArr = node.find("inputs");
        XmlNode outputsArr = node.find("outputs");
        if (inputsArr == null) inputsArr = XmlUtils.emptyNode();
        if (outputsArr == null) outputsArr = XmlUtils.emptyNode();

        List<XmlNode> inputs = inputsArr.down();
        List<XmlNode> outputs = outputsArr.down();

        String className = node.getAttr("class").asStringOption().unwrapOrNull();

        XmlNode data = node.find("data");

        RenderPass.InputTextureDef[] inputTex = new RenderPass.InputTextureDef[inputs.size()];
        for (int i = 0; i < inputs.size(); i++) {
            inputTex[i] = buildInputTextures(inputs.get(i));
        }

        RenderPass.OutputTextureDef[] outputTex = new RenderPass.OutputTextureDef[outputs.size()];
        for (int i = 0; i < outputs.size(); i++) {
            outputTex[i] = buildOutputTextures(outputs.get(i));
        }

        return new RenderPass.Def(order, nameIdent, parentIdent, className, inputTex, outputTex, data);
    }

    private static RenderPass.InputTextureDef buildInputTextures(XmlNode input) {
        String name = input.getAttrText("name");
        String source = input.getAttr("source").asStringOption().unwrapOrNull();
        SegmentedPath sourcePath = new SegmentedPath(source);
        return new RenderPass.InputTextureDef(name, sourcePath);
    }

    private static RenderPass.OutputTextureDef buildOutputTextures(XmlNode output) {
        String name = output.getAttrText("name");
        if (output.getName().getPath().equalsIgnoreCase("screen")) {
            return new RenderPass.OutputTextureDef(name, null,
                    RenderPass.TextureType.SCREEN, Format.BGRA8_SRGB, 0, 0, 1);
        }
        SegmentedPath sourcePath = output.getAttr("source").map(SegmentedPath::new).unwrapOrNull();

        int width = output.getAttr("width").asIntOption().unwrapOrDefault();
        int height = output.getAttr("height").asIntOption().unwrapOrDefault();
        float scale = output.getAttr("scale").asFloatOption().unwrapOr(1f);

        RenderPass.TextureType type = RenderPass.TextureType.fromString(output.getAttr("type").asStringOption().unwrapOr("COLOR"));
        Format format = Format.valueOfOption(output.getAttr("format").asStringOption().unwrapOrNull()).unwrapOr(Format.RGBA16F);

        return new RenderPass.OutputTextureDef(name, sourcePath, type, format, width, height, scale);
    }

    public static RenderGraph.Def parseRenderGraph(Context context, XmlDocument document, RenderPassReconstructor globalReconstructor) throws SchemaMismatchException {
        XmlNode node = document.getRoot();
        //document.validate(RENDER_GRAPH_SCHEMA.assume(context));

        return parseRenderGraph0(context, node, globalReconstructor);
    }

    private static RenderGraph.Def parseRenderGraph0(Context context, XmlNode node, RenderPassReconstructor globalReconstructor) {
        String name = node.getAttrText("name");
        XmlNode passes = node.find("passes");

        List<XmlNode> values = passes.down();
        RenderPass.Def[] defs = new RenderPass.Def[values.size()];
        RenderPassReconstructor reconstructor = new RenderPassReconstructor(globalReconstructor);
        for (int i = 0; i < values.size(); i++) {
            XmlNode passNode = values.get(i);
            String nodeName = passNode.getName().getPath();
            if (RenderPass.IMAGE_TO_SCREEN_KEY.equals(nodeName)) {
                defs[i] = new RenderPass.Def(
                        i,
                        RenderPass.IMAGE_TO_SCREEN_IDENT,
                        null,
                        ImageToScreenRenderPass.class.getName(),
                        new RenderPass.InputTextureDef[0],
                        new RenderPass.OutputTextureDef[0],
                        //its fine to put passNode here as data because it has the "source" attrib on it
                        passNode
                );
            } else {
                defs[i] = parseRenderPass0(context, passNode, i);
            }

            reconstructor.onRenderPassParsed(defs[i]);
        }

        Identifier nameIdent = context.id(name);
        return new RenderGraph.Def(nameIdent, reconstructor);
    }
}
