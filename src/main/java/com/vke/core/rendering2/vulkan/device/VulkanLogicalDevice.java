package com.vke.core.rendering2.vulkan.device;

import com.vke.api.rendering2.renderer.QueueType;
import com.vke.core.VkeProperties;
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
    public final Map<QueueType, Integer> bestQueues = new EnumMap<>(QueueType.class);
    public final Map<QueueType, VulkanQueue> queues = new EnumMap<>(QueueType.class);
    private VkDevice vk;

    public VulkanLogicalDevice(VulkanRenderSystem sys, VulkanRenderDevice device, Set<String> extensions) {
        this.sys = sys;
        this.device = device;

        initDevice(extensions);
        initQueues();
    }

    private void initDevice(Set<String> devExts) {
        int requestedBits = sys.getProperty(VkeProperties.VULKAN_REQUIRED_QUEUE_FAMILY_BITS);

        Set<QueueType> requestedQueues = VulkanUtils.getAvailableQueues(requestedBits);
        Map<QueueType, Integer> bestScores = new EnumMap<>(QueueType.class);

        VkQueueFamilyProperties2.Buffer queues = device.getPhysicalDevice().queueFamilyBuffer;
        for (int i = 0; i < queues.capacity(); i++) {
            VkQueueFamilyProperties2 props = queues.get(i);

            int flags = props.queueFamilyProperties().queueFlags();
            int queueCount = props.queueFamilyProperties().queueCount();

            Set<QueueType> availableTypes = VulkanUtils.getAvailableQueues(flags);

            for (QueueType requested : requestedQueues) {
                if (!BitUtils.bitsContains(flags, VulkanUtils.queueTypeToVk(requested))) continue;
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

            VulkanDeviceFeatures features = sys.getProperty(VkeProperties.VULKAN_REQUIRED_DEVICE_FEATURES);
            PointerBuffer extensions = StringUtils.wrap(stack, devExts);

            VkDeviceCreateInfo createInfo = VkDeviceCreateInfo.calloc(stack)
                    .sType$Default()
                    .pNext(features.base())
                    .ppEnabledExtensionNames(extensions)
                    .pQueueCreateInfos(queueCreateInfos);

            PointerBuffer pLogicalDevice = stack.mallocPointer(1);
            int err = VK14.vkCreateDevice(device.getPhysicalVkDevice(), createInfo, null, pLogicalDevice);
            if (err != VK14.VK_SUCCESS) {
                sys.throwException(new IllegalStateException("Failed to create logical device. Error code: " + err), HERE);
            }

            vk = new VkDevice(pLogicalDevice.get(0), device.getPhysicalVkDevice(), createInfo);
        }
    }
    private void initQueues() {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            for (var e : bestQueues.entrySet()) {
                PointerBuffer pQueue = stack.mallocPointer(1);
                VK14.vkGetDeviceQueue(vk, e.getValue(), 0, pQueue);

                VkQueue q = new VkQueue(pQueue.get(0), vk);
                VulkanQueue queue = new VulkanQueue(q, e.getValue(), e.getKey());

                queues.put(e.getKey(), queue);
            }
        }
    }

    public VulkanQueue choosePresentQueue(long surface) {
        VulkanQueue graphics = getQueue(QueueType.Graphics);
        VkPhysicalDevice phys = device.getPhysicalVkDevice();

        int[] pOut = new int[] { 0 };
        if (VulkanUtils.isPresentSupported(pOut, phys, graphics, surface)) {
            return graphics;
        } else {
            VulkanQueue best = null;
            int maxScore = 0;
            for (VulkanQueue q : queues.values()) {
                int score = 1;
                if (!VulkanUtils.isPresentSupported(pOut, phys, q, surface)) continue;

                if (q.getQueueType() == QueueType.Graphics) score += 250;

                if (score > maxScore) {
                    best = q;
                    maxScore = score;
                }
            }

            return best;
        }
    }

    public VulkanQueue getQueue(QueueType type) {
        return queues.get(type);
    }

    public VkDevice getDevice() {
        return this.vk;
    }

    @Override
    public void free() {
        VK14.vkDestroyDevice(vk, null);
    }
}
