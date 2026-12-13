package com.vke.core.rendering2.vulkan.device;

import com.vke.api.rendering2.vulkan.VkQueueType;
import com.vke.core.file.deflate.decompress.BitUtils;
import com.vke.core.rendering2.vulkan.VulkanRenderSystem;
import com.vke.core.rendering2.vulkan.VulkanUtils;
import com.vke.utils.StringUtils;
import com.vke.utils.io.Disposable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.vulkan.*;

import java.nio.FloatBuffer;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public class VulkanLogicalDevice implements Disposable {
    private static final String HERE = "VulkanLogicalDevice";

    private final VulkanRenderSystem sys;
    private final VulkanRenderDevice device;

    //TODO: Become private
    public final Map<VkQueueType, Integer> bestQueues = new EnumMap<>(VkQueueType.class);
    //public final Map<VkQueueType, >
    public VkDevice vk;

    public VulkanLogicalDevice(VulkanRenderSystem sys, VulkanRenderDevice device, Set<String> extensions) {
        this.sys = sys;
        this.device = device;

        initDevice(extensions);
    }

    private void initDevice(Set<String> devExts) {
        int requestedBits = VulkanUtils.ensureValidQueueFamilyBits(sys);

        Set<VkQueueType> requestedQueues = VulkanUtils.getAvailableQueues(requestedBits);
        Map<VkQueueType, Integer> bestScores = new EnumMap<>(VkQueueType.class);

        VkQueueFamilyProperties2.Buffer queues = device.getPhysicalDevice().queueFamilyBuffer;
        for (int i = 0; i < queues.capacity(); i++) {
            VkQueueFamilyProperties2 props = queues.get(i);

            int flags = props.queueFamilyProperties().queueFlags();
            int queueCount = props.queueFamilyProperties().queueCount();

            Set<VkQueueType> availableTypes = VulkanUtils.getAvailableQueues(flags);

            for (VkQueueType requested : requestedQueues) {
                if (!BitUtils.bitsContains(flags, requested.getIntVal())) continue;
                int score = VulkanUtils.scoreQueueFamily(availableTypes, requested, queueCount);

                Integer bestScore = bestScores.get(requested);
                if (bestScore == null || score > bestScore) {
                    bestScores.put(requested, score);
                    bestQueues.put(requested, i);
                }
            }
        }

        Set<Integer> uniqueIndices = new HashSet<>(bestQueues.values());

        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkDeviceQueueCreateInfo.Buffer queueCreateInfos = VkDeviceQueueCreateInfo.calloc(uniqueIndices.size(), stack);
            int counter = 0;
            for (Integer idx : uniqueIndices) {
                FloatBuffer priorities = stack.floats(1.0f);
                queueCreateInfos.get(counter++)
                        .sType$Default()
                        .queueFamilyIndex(idx)
                        .pQueuePriorities(priorities);
            }

            VulkanDeviceFeatures features = VulkanUtils.ensureValidDeviceFeatures(sys);
            PointerBuffer extensions = StringUtils.wrap(stack, devExts);

            VkDeviceCreateInfo createInfo = VkDeviceCreateInfo.calloc(stack)
                    .sType$Default()
                    .pNext(features.base())
                    .ppEnabledExtensionNames(extensions)
                    .pQueueCreateInfos(queueCreateInfos);

            PointerBuffer pLogicalDevice = stack.mallocPointer(1);
            int err = VK14.vkCreateDevice(device.physicalDevice.device, createInfo, null, pLogicalDevice);
            if (err != VK14.VK_SUCCESS) {
                sys.throwException(new IllegalStateException("Failed to create logical device. Error code: " + err), HERE);
            }

            vk = new VkDevice(pLogicalDevice.get(0), device.physicalDevice.device, createInfo);
        }
    }

    @Override
    public void free() {

    }
}
