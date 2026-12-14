package com.vke.api.rendering2.renderer.data;

public enum BufferUsage {
    TransferSrc,
    TransferDst,

    UniformTexel,
    StorageTexel,

    UBO,
    SSBO,

    IBO,
    VBO,

    Indirect,

    DeviceAddress
}
