package com.vke.api.rendering.vulkan.pipeline;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.r.R;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.abstraction.renderer.enums.CompareOp;
import com.vke.api.rendering.abstraction.renderer.enums.ShaderType;
import com.vke.api.rendering.abstraction.renderer.enums.texture.Format;
import com.vke.api.rendering.abstraction.renderer.shader.Shader;
import com.vke.api.rendering.abstraction.renderer.shader.ShaderProgram;
import com.vke.core.Context;
import com.vke.core.Identifier;
import com.vke.core.parsing.config.utils.XmlUtils;
import com.vke.utils.StringUtils;
import com.vke.utils.Utils;
import com.vke.utils.exception.Unreachable;
import com.vke.utils.iter.helpers.option.None;
import com.vke.utils.iter.helpers.option.Option;
import com.vke.utils.iter.helpers.option.Some;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;

public class PipelineParser {
    public static RenderPipelineData parsePipeline(XmlDocument doc, Context context) throws IOException {
        XmlNode root = doc.getRoot();
        if (!"pipeline".equals(root.getName().getPath())) {
            String error = "Even tho it doesnt matter, i would like the pipelines xml to have a <pipeline> root tag. Just to have them be recognizable easily :)";
            throw new Unreachable(XmlUtils.throwExceptionOnNode(root, error));
        }

        RenderPipelineData data = new RenderPipelineData();
        parseShaders(data, root, context);
        parseAttachments(data, root, context);

        if (optionalBool(root, "primitiveRestartEnable") instanceof Some(Boolean val)) {
            data.primitiveRestartEnable = val;
        }
        if (optionalField(root, "topology", RenderPipelineData.Topology::valueOfOption, RenderPipelineData.Topology.values()) instanceof Some(RenderPipelineData.Topology val)) {
            data.topology = val;
        }
        if (optionalField(root, "polygonMode", RenderPipelineData.PolygonMode::valueOfOption, RenderPipelineData.PolygonMode.values()) instanceof Some(RenderPipelineData.PolygonMode val)) {
            data.polygonMode = val;
        }
        if (optionalField(root, "cullMode", RenderPipelineData.CullMode::valueOfOption, RenderPipelineData.CullMode.values()) instanceof Some(RenderPipelineData.CullMode val)) {
            data.cullMode = val;
        }
        if (optionalField(root, "windingOrder", RenderPipelineData.WindingOrder::valueOfOption, RenderPipelineData.WindingOrder.values()) instanceof Some(RenderPipelineData.WindingOrder val)) {
            data.windingOrder = val;
        }
        if (optionalFloat(root, "lineWidth") instanceof Some(Float val)) {
            data.lineWidth = val;
        }
        if (optionalBool(root, "depthBiasEnable") instanceof Some(Boolean val)) {
            data.depthBiasEnable = val;
        }
        if (optionalFloat(root, "depthBiasConstFactor") instanceof Some(Float val)) {
            data.depthBiasConstFactor = val;
        }
        if (optionalFloat(root, "depthBiasClamp") instanceof Some(Float val)) {
            data.depthBiasClamp = val;
        }
        if (optionalFloat(root, "depthBiasSlopeFactor") instanceof Some(Float val)) {
            data.depthBiasSlopeFactor = val;
        }

        if (optionalFloat4(root, "blendConstants") instanceof Some(float[] val)) {
            data.blendConstants = val;
        }
        if (optionalBool(root, "autoRegisterDynamicStates") instanceof Some(Boolean val)) {
            data.autoRegisterDynamicStates = val;
        }

        return data;
    }

    private static void parseShaders(RenderPipelineData data, XmlNode root, Context context) throws IOException {
        XmlNode shaders = root.find("shaders");
        if (shaders == null) {
            throw new Unreachable(XmlUtils.throwExceptionOnNode(root, "No <shaders> tag found."));
        }
        Set<ShaderType> seenTypes = Collections.newSetFromMap(new EnumMap<>(ShaderType.class));
        List<AssetHandle<Shader>> outputShaders = new ArrayList<>();
        for (XmlNode shaderNode : shaders.down()) {
            ShaderType type = mapShaderTagNameToShaderTypeOrThrowOtherwise(shaderNode);
            if (seenTypes.contains(type)) {
                String error = String.format("Shader of type %s was declared, but in reality it is actually the second declaration! Please remove the duplicate so we can parse successfully.", type);
                XmlUtils.throwExceptionOnNode(shaderNode, error);
            }
            seenTypes.add(type);
            String src = shaderNode.getAttr("src").asStringOption().unwrapOrNull();
            if (src == null) {
                String error = """
                        Unlike earlier APIs, shader code in Vulkan has to be specified in a bytecode format as opposed to human-readable syntax like GLSL, Slang, and HLSL. This bytecode format is called SPIR-V and is designed to be used with Vulkan (a Khronos API). It is a format that can be used to write graphics and compute shaders, but we will focus on shaders used in Vulkan’s graphics pipelines in this tutorial.
                        The advantage of using a bytecode format is that the compilers written by GPU vendors to turn shader code into native code are significantly less complex. The past has shown that with human-readable syntax like GLSL, some GPU vendors were rather flexible with their interpretation of the standard. If you happen to write non-trivial shaders with a GPU from one of these vendors, then you’d risk another vendor’s drivers rejecting your code due to syntax errors, or worse, your shader running differently because of compiler bugs. With a straightforward bytecode format like SPIR-V that will hopefully be avoided.
                        In order to fullfill the above, we actually need a source, so please specify a src attribute.
                """;
                throw new Unreachable(XmlUtils.throwExceptionOnNode(shaderNode, error));
            }

            Identifier srcIdent = Identifier.ofSafe(src, context.getName());
            outputShaders.add(R.shaders.get(srcIdent));
        }
        @SuppressWarnings("all")
        ShaderProgram program = new ShaderProgram(outputShaders.toArray(AssetHandle[]::new));
        data.shaders = program;
    }

    //no bear you can not change this or your pc will explode
    private static final Map<String, ShaderType> SHADER_TYPE_MAP = Map.of(
            "vertexsh", ShaderType.VERTEX,
            "fragment", ShaderType.FRAGMENT,
            "compshad", ShaderType.COMPUTE,
            "geometrs", ShaderType.GEOMETRY
    );

    private static ShaderType mapShaderTagNameToShaderTypeOrThrowOtherwise(XmlNode node) throws IOException {
        String name = node.getName().getPath();

        ShaderType found = SHADER_TYPE_MAP.get(name);
        if (found == null) {
            String options = StringUtils.joinNiceLanguage(SHADER_TYPE_MAP.keySet().toArray(new String[0]), true);
            XmlUtils.throwExceptionOnNode(node, "Illegal shader tag <" + name + ">, available options are " + options);
        }
        return found;
    }

    //no bear you can not change this or your pc will explode 2
    private static final Map<String, RenderPipelineData.AttachmentType> ATTACHMENT_TYPE_MAP = Map.of(
            "color", RenderPipelineData.AttachmentType.COLOR,
            "depth", RenderPipelineData.AttachmentType.DEPTH,
            "stncl", RenderPipelineData.AttachmentType.STENCIL,
            "defst", RenderPipelineData.AttachmentType.DEPTH_STENCIL
    );

    private static void parseAttachments(RenderPipelineData data, XmlNode root, Context context) throws IOException {
        XmlNode attachments = root.find("attachments");
        if (attachments == null) return;

        List<XmlNode> down = attachments.down();
        RenderPipelineData.AttachmentType[] types = new RenderPipelineData.AttachmentType[down.size()];
        int hasDepth = 0, hasStencil = 0, hasDepthStencil = 0;
        for (int i = 0; i < down.size(); i++) {
            XmlNode attachment = down.get(i);
            RenderPipelineData.AttachmentType type = mapAttachmentTagNameToAttachmentTypeOrThrowOtherwise(attachment);
            switch (type) {
                case DEPTH -> hasDepth++;
                case STENCIL -> hasStencil++;
                case DEPTH_STENCIL -> hasDepthStencil++;
            }
            types[i] = type;
        }

        if (hasDepth > 1) {
            String error = "Only a single depth attachment can be used, and you gave the poor parser " + hasDepth + " >:(";
            throw new Unreachable(XmlUtils.throwExceptionOnNode(attachments, error));
        }
        if (hasStencil > 1) {
            String error = "Only a single stencil attachment can be used, and you gave the poor parser " + hasDepth + " >:(";
            throw new Unreachable(XmlUtils.throwExceptionOnNode(attachments, error));
        }
        if (hasDepthStencil > 1) {
            String error = "Only a single depth stencil attachment can be used, and you gave the poor parser " + hasDepth + " >:(";
            throw new Unreachable(XmlUtils.throwExceptionOnNode(attachments, error));
        }

        if (hasDepth + hasDepthStencil > 1) {
            String error = "It may not be allowed to use a depth attachment together with a depth stencil attachment, so i have to politely ask you to remove at least one of them in order to make your pipeline valid and vke certified :)";
            throw new Unreachable(XmlUtils.throwExceptionOnNode(attachments, error));
        }
        if (hasStencil + hasDepthStencil > 1) {
            String error = "It may not be allowed to use a stencil attachment together with a depth stencil attachment, so i have to politely ask you to remove at least one of them in order to make your pipeline valid and vke certified :)";
            throw new Unreachable(XmlUtils.throwExceptionOnNode(attachments, error));
        }

        for (int i = 0; i < types.length; i++) {
            RenderPipelineData.AttachmentType type = types[i];
            XmlNode node = down.get(i);
            switch (type) {
                case COLOR -> parseColorAttachment(data, node);
                case DEPTH -> parseDepthAttachment(data, node);
                case STENCIL -> parseStencilAttachment(data, node);
                case DEPTH_STENCIL -> {
                    parseDepthAttachment(data, node);
                    parseStencilAttachment(data, node);
                }
            }
        }
    }

    private static RenderPipelineData.AttachmentType mapAttachmentTagNameToAttachmentTypeOrThrowOtherwise(XmlNode node) throws IOException {
        String name = node.getName().getPath();

        RenderPipelineData.AttachmentType found = ATTACHMENT_TYPE_MAP.get(name);
        if (found == null) {
            String options = StringUtils.joinNiceLanguage(ATTACHMENT_TYPE_MAP.keySet().toArray(new String[0]), true);
            XmlUtils.throwExceptionOnNode(node, "Illegal attachment tag <" + name + ">, available options are " + options);
        }
        return found;
    }

    private static <T> Option<T> optionalField(XmlNode node, String name, Function<String, Option<T>> producer, Object[] items) throws IOException {
        Option<Option<T>> o = node.getAttr(name).map(producer);
        return switch (o) {
            case Some(Some(T val)) -> Option.some(val);
            case Some(None<?> _) -> {
                String pick = node.getAttrText(name);
                String options = StringUtils.joinNiceLanguage(items, true);
                String error = "Illegal " + name + ". The options are " + options + ". Your pick " + pick + " is actually not a part of ts list.";
                throw new Unreachable(XmlUtils.throwExceptionOnNode(node, error));
            }
            case None() -> Option.none();
        };
    }

    private static Option<Boolean> optionalBool(XmlNode node, String name) throws IOException {
        return optionalField(node, name, s -> switch (s) {
            case "true" -> Option.some(true);
            case "false" -> Option.some(false);
            default -> Option.none();
        }, Utils.arr("true", "false"));
    }

    private static Option<Float> optionalFloat(XmlNode node, String name) throws IOException {
        //ts is so peak
        Object[] items = Utils.arr("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", ".", "any combination of these");
        return optionalField(node, name, s -> Option.useIfNotFaulty(() -> Float.parseFloat(s)), items);
    }

    private static Option<float[]> optionalFloat4(XmlNode node, String name) throws IOException {
        Object[] items = Utils.arr("a 4-elements comma-separated list of floats (each float is trimmed so spaces are allowed sir!)");
        return optionalField(node, name, s -> {
            StringTokenizer tokenizer = new StringTokenizer(s, ",");
            int tokensLen = tokenizer.countTokens();
            if (tokensLen != 4) {
                return Option.none();
            }
            float[] floats = new float[4];
            for (int i = 0; i < 4; i++) {
                String tkn = tokenizer.nextToken().trim();
                try {
                    floats[i] = Float.parseFloat(tkn);
                } catch (Exception _) {
                    return Option.none();
                }
            }
            return Option.some(floats);
        }, items);
    }

    private static void handleAttachment(RenderPipelineData.AttachmentInfo info, XmlNode node) throws IOException {
        if (optionalField(node, "format", Format::valueOfOption, Format.values()) instanceof Some(Format val)) {
            info.format = val;
        }
    }

    private static void parseColorAttachment(RenderPipelineData data, XmlNode node) throws IOException {
        RenderPipelineData.ColorAttachmentInfo info = new RenderPipelineData.ColorAttachmentInfo();
        handleAttachment(info, node);

        //TODO write mask or whatever i dont know what it does and what the user can input probably not an int id guess

        if (optionalBool(node, "blendEnable") instanceof Some(Boolean val)) {
            info.blendEnable = val;
        }

        if (optionalField(node, "srcBlendFactor", RenderPipelineData.BlendFactor::valueOfOption, RenderPipelineData.BlendFactor.values()) instanceof Some(RenderPipelineData.BlendFactor val)) {
            info.srcBlendFactor = val;
        }
        if (optionalField(node, "dstBlendFactor", RenderPipelineData.BlendFactor::valueOfOption, RenderPipelineData.BlendFactor.values()) instanceof Some(RenderPipelineData.BlendFactor val)) {
            info.dstBlendFactor = val;
        }
        if (optionalField(node, "srcAlphaBlendFactor", RenderPipelineData.BlendFactor::valueOfOption, RenderPipelineData.BlendFactor.values()) instanceof Some(RenderPipelineData.BlendFactor val)) {
            info.srcAlphaBlendFactor = val;
        }
        if (optionalField(node, "dstAlphaBlendFactor", RenderPipelineData.BlendFactor::valueOfOption, RenderPipelineData.BlendFactor.values()) instanceof Some(RenderPipelineData.BlendFactor val)) {
            info.dstAlphaBlendFactor = val;
        }
        if (optionalField(node, "colorBlendOperation", RenderPipelineData.BlendOperation::valueOfOption, RenderPipelineData.BlendOperation.values()) instanceof Some(RenderPipelineData.BlendOperation val)) {
            info.colorBlendOperation = val;
        }
        if (optionalField(node, "alphaBlendOperation", RenderPipelineData.BlendOperation::valueOfOption, RenderPipelineData.BlendOperation.values()) instanceof Some(RenderPipelineData.BlendOperation val)) {
            info.alphaBlendOperation = val;
        }

        if (data.colorAttachments == null) {
            data.colorAttachments = new ArrayList<>();
        }

        data.colorAttachments.add(info);
    }

    private static void parseDepthAttachment(RenderPipelineData data, XmlNode node) throws IOException {
        RenderPipelineData.DepthAttachmentInfo info = new RenderPipelineData.DepthAttachmentInfo();
        handleAttachment(info, node);

        if (optionalBool(node, "depthTestEnable") instanceof Some(Boolean val)) {
            info.depthTestEnable = val;
        }
        if (optionalBool(node, "depthWriteEnable") instanceof Some(Boolean val)) {
            info.depthWriteEnable = val;
        }

        if (optionalField(node, "depthCompareOperation", CompareOp::valueOfOption, CompareOp.values()) instanceof Some(CompareOp val)) {
            info.depthCompareOp = val;
        }

        data.depthAttachment = info;
    }

    private static void parseStencilAttachment(RenderPipelineData data, XmlNode node) throws IOException {
        RenderPipelineData.StencilAttachmentInfo info = new RenderPipelineData.StencilAttachmentInfo();
        handleAttachment(info, node);

        if (optionalBool(node, "stencilTestEnable") instanceof Some(Boolean val)) {
            info.stencilTestEnable = val;
        }

        info.frontStencilOp = parseStencilOpState(node, "frontOperation");
        info.backStencilOp = parseStencilOpState(node, "backOperation");

        data.stencilAttachment = info;
    }

    private static RenderPipelineData.StencilOpState parseStencilOpState(XmlNode parent, String name) throws IOException {
        XmlNode node = parent.find(name);
        RenderPipelineData.StencilOpState defaultState = new RenderPipelineData.StencilOpState();
        if (node == null) return defaultState;

        //TODO here as well the integers idk what they are and what they take

        RenderPipelineData.StencilOp failOp = defaultState.failOp();
        if (optionalField(node, "failOp", RenderPipelineData.StencilOp::valueOfOption, RenderPipelineData.StencilOp.values()) instanceof Some(RenderPipelineData.StencilOp val)) {
            failOp = val;
        }
        RenderPipelineData.StencilOp passOp = defaultState.passOp();
        if (optionalField(node, "passOp", RenderPipelineData.StencilOp::valueOfOption, RenderPipelineData.StencilOp.values()) instanceof Some(RenderPipelineData.StencilOp val)) {
            passOp = val;
        }
        RenderPipelineData.StencilOp depthFailOp = defaultState.depthFailOp();
        if (optionalField(node, "depthFailOp", RenderPipelineData.StencilOp::valueOfOption, RenderPipelineData.StencilOp.values()) instanceof Some(RenderPipelineData.StencilOp val)) {
            depthFailOp = val;
        }
        CompareOp compareOp = defaultState.compareOp();
        if (optionalField(node, "compareOp", CompareOp::valueOfOption, CompareOp.values()) instanceof Some(CompareOp val)) {
            compareOp = val;
        }

        return new RenderPipelineData.StencilOpState(failOp, passOp, depthFailOp, compareOp, defaultState.compareMask(), defaultState.writeMask(), defaultState.reference());
    }
}
