package com.vke.api.rendering2.renderer.data;

public enum MemoryUsage {
    Unknown,

    GpuOnly,
    CpuOnly,
    CpuToGpu,
    GpuToCpu,

    GpuLazilyAllocated,

    Auto,
    AutoPreferDevice,
    AutoPreferHost
}
