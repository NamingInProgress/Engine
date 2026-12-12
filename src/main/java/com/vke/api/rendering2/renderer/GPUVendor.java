package com.vke.api.rendering2.renderer;

public enum GPUVendor {
    NVIDIA(0x10DE),
    AMD(0x1002),
    Intel(0x8086),
    ARM(0x13B5),
    Qualcomm(0x5143),
    Apple(0x106B),
    Unknown(0x0000);

    public final int vendorID;

    GPUVendor(int vendorID) {
        this.vendorID = vendorID;
    }

    public static GPUVendor fromBits(int vendorID) {
        for (GPUVendor vendor : GPUVendor.values()) {
            if (vendor.vendorID == vendorID) return vendor;
        }
        return GPUVendor.Unknown;
    }
}
