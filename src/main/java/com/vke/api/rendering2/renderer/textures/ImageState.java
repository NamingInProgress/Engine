package com.vke.api.rendering2.renderer.textures;

import com.vke.api.rendering2.renderer.sync.AccessType;
import com.vke.api.rendering2.renderer.sync.PipelineStage;

import java.util.EnumSet;

public record ImageState(ImageLayout layout, EnumSet<PipelineStage> stage, EnumSet<AccessType> access) {
    public static final ImageState Undefined = new ImageState(ImageLayout.Undefined, PipelineStage.None, AccessType.None);

    public static final ImageState TransferDst = new ImageState(ImageLayout.TransferDst, PipelineStage.Transfer, AccessType.TransferWrite);
    public static final ImageState TransferSrc = new ImageState(ImageLayout.TransferSrc, PipelineStage.Transfer, AccessType.TransferRead);

    public static final ImageState ColorAttachmentWrite = new ImageState(ImageLayout.ColorAttachment, PipelineStage.ColorAttachmentOutput, AccessType.ColorAttachmentWrite);
    public static final ImageState ColorAttachmentRead = new ImageState(ImageLayout.ColorAttachment, PipelineStage.ColorAttachmentOutput, AccessType.ColorAttachmentRead);

    public static final ImageState DepthStencilWrite = new ImageState(ImageLayout.DepthStencilAttachment, EnumSet.of(PipelineStage.EarlyFragmentTests, PipelineStage.LateFragmentTests), AccessType.DepthStencilAttachmentWrite);
    public static final ImageState DepthStencilRead = new ImageState(ImageLayout.DepthStencilAttachment, EnumSet.of(PipelineStage.EarlyFragmentTests, PipelineStage.LateFragmentTests), AccessType.DepthStencilAttachmentRead);

    public static final ImageState FragmentShaderRead = new ImageState(ImageLayout.ShaderReadonly, PipelineStage.FragmentShader, AccessType.ShaderRead);
    public static final ImageState VertexShaderRead = new ImageState(ImageLayout.ShaderReadonly, PipelineStage.VertexShader, AccessType.ShaderRead);
    public static final ImageState ComputeShaderRead = new ImageState(ImageLayout.ShaderReadonly, PipelineStage.ComputeShader, AccessType.ShaderRead);
    public static final ImageState ComputeShaderWrite = new ImageState(ImageLayout.General, PipelineStage.ComputeShader, AccessType.ShaderWrite);

    public static final ImageState GeneralShaderRead = new ImageState(ImageLayout.General, PipelineStage.AllCommands, AccessType.ShaderRead);
    public static final ImageState GeneralShaderWrite = new ImageState(ImageLayout.General, PipelineStage.AllCommands, AccessType.ShaderWrite);

    public static final ImageState Present = new ImageState(ImageLayout.Present, PipelineStage.AllCommands, AccessType.None);

    public ImageState(ImageLayout layout, PipelineStage stage, AccessType access) {
        this(layout, EnumSet.of(stage), EnumSet.of(access));
    }

    public ImageState(ImageLayout layout, EnumSet<PipelineStage> stage, AccessType access) {
        this(layout, stage, EnumSet.of(access));
    }

    public ImageState(ImageLayout layout, PipelineStage stage, EnumSet<AccessType> access) {
        this(layout, EnumSet.of(stage), access);
    }
}
