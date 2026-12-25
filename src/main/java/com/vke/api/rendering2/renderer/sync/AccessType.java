package com.vke.api.rendering2.renderer.sync;

public enum AccessType {
    None,

    ShaderRead,
    ShaderWrite,

    ColorAttachmentRead,
    ColorAttachmentWrite,

    DepthStencilAttachmentRead,
    DepthStencilAttachmentWrite,

    TransferRead,
    TransferWrite,

    IndirectCommandRead,
    VertexAttributeRead,
    IndexRead,

    HostRead,
    HostWrite
}
