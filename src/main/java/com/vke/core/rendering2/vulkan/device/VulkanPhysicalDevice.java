package com.vke.core.rendering2.vulkan.device;

import com.vke.api.rendering2.renderer.GPUVendor;
import com.vke.core.memory.AutoHeapAllocator;
import com.vke.utils.io.Disposable;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.vulkan.*;

import java.nio.ByteBuffer;
import java.nio.IntBuffer;

public class VulkanPhysicalDevice implements Disposable {
    private final VkPhysicalDevice device;
    public final VkPhysicalDeviceProperties props;
    public final VkPhysicalDeviceProperties2 props2;
    public final VkPhysicalDeviceDriverProperties driverProps;
    public final VkPhysicalDeviceMemoryProperties memoryProps;
    public final VkExtensionProperties.Buffer extensionBuffer;
    public final VkQueueFamilyProperties2.Buffer queueFamilyBuffer;
    public final GPUVendor vendor;

    private final AutoHeapAllocator alloc;

    public VulkanPhysicalDevice(VkPhysicalDevice vk) {
        this.device = vk;
        this.alloc = new AutoHeapAllocator();

        props = alloc.callocStruct(VkPhysicalDeviceProperties.ALIGNOF, VkPhysicalDeviceProperties.SIZEOF, VkPhysicalDeviceProperties::new);
        VK14.vkGetPhysicalDeviceProperties(vk, props);

        driverProps = alloc.callocStruct(VkPhysicalDeviceDriverProperties.ALIGNOF, VkPhysicalDeviceDriverProperties.SIZEOF, VkPhysicalDeviceDriverProperties::new)
                .sType$Default();

        props2 = alloc.callocStruct(VkPhysicalDeviceProperties2.ALIGNOF, VkPhysicalDeviceProperties2.SIZEOF, VkPhysicalDeviceProperties2::new)
                .sType$Default()
                .pNext(driverProps.address());
        VK14.vkGetPhysicalDeviceProperties2(vk, props2);

        memoryProps = alloc.callocStruct(VkPhysicalDeviceMemoryProperties.ALIGNOF, VkPhysicalDeviceMemoryProperties.SIZEOF, VkPhysicalDeviceMemoryProperties::new);
        VK14.vkGetPhysicalDeviceMemoryProperties(vk, memoryProps);

        try (MemoryStack stack = MemoryStack.stackPush()) {
            // TODO: Check for layer extensions
            IntBuffer count = stack.mallocInt(1);
            VK14.vkEnumerateDeviceExtensionProperties(vk, (ByteBuffer) null, count, null);

            extensionBuffer = alloc.callocBuffer(VkExtensionProperties.ALIGNOF, VkExtensionProperties.SIZEOF, count.get(0), VkExtensionProperties.Buffer::new);
            VK14.vkEnumerateDeviceExtensionProperties(vk, (ByteBuffer) null, count, extensionBuffer);

            VK14.vkGetPhysicalDeviceQueueFamilyProperties2(vk, count, null);

            queueFamilyBuffer = alloc.callocBuffer(VkQueueFamilyProperties2.ALIGNOF, VkQueueFamilyProperties2.SIZEOF, count.get(0), VkQueueFamilyProperties2.Buffer::new);
            for (int i = 0; i < count.get(0); i++) {
                queueFamilyBuffer.get(i)
                        .sType$Default()
                        .pNext(MemoryUtil.NULL);
            }

            VK14.vkGetPhysicalDeviceQueueFamilyProperties2(vk, count, queueFamilyBuffer);
        }

        this.vendor = GPUVendor.fromBits(props.vendorID());
    }

    public VKCapabilitiesInstance getCapabilitiesInstance() {
        return this.device.getCapabilities();
    }

    public String getName() {
        return this.props.deviceNameString();
    }

    public VkPhysicalDevice getDevice() {
        return device;
    }

    @Override
    public void free() {
        alloc.close();
    }
}
