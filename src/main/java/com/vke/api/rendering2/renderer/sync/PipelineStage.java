package com.vke.api.rendering2.renderer.sync;

public enum PipelineStage {
    None,

    VertexShader,
    FragmentShader,
    ComputeShader,
    GeometryShader,
    TessellationControlShader,
    TessellationEvaluatioinShader,

    ColorAttachmentOutput,
    EarlyFragmentTests,
    LateFragmentTests,

    Transfer,
    DrawIndirect,
    VertexInput,
    Host,
    AllCommands
}
