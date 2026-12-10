package com.vke.core.rendering.vulkan;

import com.vke.api.event2.Event;
import com.vke.core.rendering.vulkan.device.PhysicalDevice;
import org.lwjgl.vulkan.VkAllocationCallbacks;
import org.lwjgl.vulkan.VkInstanceCreateInfo;

public class VKEvents {

    public static class PreInstanceCreated implements Event {
        public final VkInstanceCreateInfo createInfo;
        public VkAllocationCallbacks callbacks = null;

        public PreInstanceCreated(VkInstanceCreateInfo createInfo) {
            this.createInfo = createInfo;
        }
    }

    public static class InstanceCreated implements Event {}

    public static class InstanceDestroyed implements Event {}

    public static class EvaluatePhysicalDevice implements Event {
        public final PhysicalDevice dev;
        public final int score;
        public final long surface;

        public EvaluatePhysicalDevice(PhysicalDevice dev, long surface, int score) {
            this.dev = dev;
            this.score = score;
            this.surface = surface;
        }
    }

    public static class ChosePhysicalDevice implements Event {
        public final PhysicalDevice dev;
        public final int score;

        public ChosePhysicalDevice(PhysicalDevice dev, int score) {
            this.dev = dev;
            this.score = score;
        }
    }

    public static class LogicalDeviceInit implements Event {

    }

    public static class LogicalDeviceCreated implements Event {

    }

    public static class Loaded implements Event {}

}
