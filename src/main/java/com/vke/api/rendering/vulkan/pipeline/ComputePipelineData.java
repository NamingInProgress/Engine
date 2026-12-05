package com.vke.api.rendering.vulkan.pipeline;

import com.vke.api.assets.r.R;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.api.rendering.abstraction.renderer.shader.ShaderProgram;
import com.vke.api.rendering.vulkan.descriptors.info.DescriptorsInfo;
import com.vke.core.Identifier;
import com.vke.core.rendering.vulkan.shader.VKShaderProgram;
import com.vke.utils.Utils;
import com.vke.utils.iter.helpers.option.Option;

public class ComputePipelineData {

    // WARNING! THESE FIELDS ARE RESOLVED ONLY DURING PIPELINE CREATION, WHICH MEANS THEY WILL NOT BE AVAILABLE BEFOREHAND!
    public DescriptorsInfo additionalDescriptorInfo;
    public VKShaderProgram compiledShaders;

    public ShaderProgram shader;

    private static final String
            SHADER_NAME = "shader",
            DYNAMIC_BUFFERS_ARRAY_NAME = "dynamicBuffers",
            RUNTIME_SIZE_ARRAYS_NAME = "runtimeSizeArrays";

    private static final String
            RUNTIME_SIZE_ARRAYS_NAME_NAME = "name",
            RUNTIME_SIZE_ARRAYS_SIZE_NAME = "size";

    public static ComputePipelineData fromConfig(XmlDocument document) {
        XmlNode root = document.getRoot();
        ComputePipelineData cd = new ComputePipelineData();
        cd.shader = shaders(root);
        cd.additionalDescriptorInfo = descriptorsInfo(root);

        return cd;
    }

    private static ShaderProgram shaders(XmlNode parent) {
        Option<String> shaderIdentPath = parent.getAttr(SHADER_NAME).asStringOption();
        if (shaderIdentPath.isNone()) throw new IllegalStateException("Cannot create compute pipeline without a shader!");
        Identifier ident = Identifier.of(shaderIdentPath.unwrap());

        return new ShaderProgram(Utils.arr(R.shaders.get(ident)));
    }

    public static DescriptorsInfo descriptorsInfo(XmlNode parent) {
        DescriptorsInfo di = new DescriptorsInfo();

        XmlNode dynamicBuffers = parent.find(DYNAMIC_BUFFERS_ARRAY_NAME);
        if (dynamicBuffers != null) {
            for (XmlNode n : dynamicBuffers.down()) {
                String name = n.getContentText();
                di.dynamicBuffers.add(name);
            }
        }

        XmlNode runtimeSizeArrays = parent.find(RUNTIME_SIZE_ARRAYS_NAME);
        if (runtimeSizeArrays != null) {
            for (XmlNode n : runtimeSizeArrays.down()) {
                String name = n.getAttrText(RUNTIME_SIZE_ARRAYS_NAME_NAME);
                int size = n.getAttr(RUNTIME_SIZE_ARRAYS_SIZE_NAME).asInt();

                if (size < 1) throw new IllegalStateException("Cannot create runtime size array of size " + size);

                di.runtimeSizeArraySizes.put(name, size);
            }
        }

        return di;
    }

}
