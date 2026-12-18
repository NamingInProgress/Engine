package com.vke.core.rendering2.vulkan;

import com.vke.api.event2.CancellableEvent;
import com.vke.api.event2.Event;
import com.vke.api.rendering2.renderer.swapchain.VSyncMode;
import com.vke.core.Context;
import com.vke.core.rendering2.vulkan.device.VulkanPhysicalDevice;
import com.vke.core.rendering2.vulkan.swapchain.VulkanSwapchain;
import com.vke.core.rendering2.vulkan.window.VulkanSurface;
import com.vke.utils.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.vulkan.VkAllocationCallbacks;

import java.nio.IntBuffer;
import java.util.Collections;
import java.util.Objects;
import java.util.Set;

public class VulkanEvents {
    public record InstanceExtensionCollectionEvent(Set<String> extensions) implements Event {
        public void addExtension(String ext) {
                this.extensions.add(ext);
            }
        public void addExtensions(String... exts) {
            Collections.addAll(this.extensions, exts);
        }
        public void addExtensions(PointerBuffer buf) {
            this.extensions.addAll(StringUtils.unwrap(buf));
        }
        public boolean hasExtension(String ext) {
            return this.extensions.contains(ext);
        }

        @Override
        public Set<String> extensions() {
            return Collections.unmodifiableSet(extensions);
        }
    }
    public record ValidationLayersCollectionEvent(Set<String> layers) implements Event {
        public void addLayer(String ext) {
                this.layers.add(ext);
            }
        public void addLayers(String... exts) {
            Collections.addAll(this.layers, exts);
        }
        public void addLayers(PointerBuffer buf) {
            this.layers.addAll(StringUtils.unwrap(buf));
        }
        public boolean hasLayer(String ext) {
            return this.layers.contains(ext);
        }

        @Override
        public Set<String> layers() {
            return Collections.unmodifiableSet(layers);
        }
    }
    public static final class PreInstanceCreated implements Event {
        private final Context ctx;

        private VkAllocationCallbacks callbacks = null;
        private String setter;

        public PreInstanceCreated(Context ctx) {
            this.ctx = ctx;
        }

        /**
         * It is the setters responsibility to later free this struct once the appropriate event has been called.
         * @param setter The caller of this method, to be used if another setter tries to call this method.
         * @param callbacks The VkAllocationCallbacks structure to be used.
         */
        public void setCallbacks(@NotNull String setter, @Nullable VkAllocationCallbacks callbacks) {
            if (this.callbacks != null) {
                ctx.throwException(new IllegalStateException("VkAllocationCallbacks have already been set by " + this.setter +
                        " and they can not be replaced"), "PreInstanceCreated Vulkan Event");
            }
            this.callbacks = callbacks;
            this.setter = setter;
        }

        public VkAllocationCallbacks getCallbacks() {
            return this.callbacks;
        }
    }

    public record DeviceExtensionCollectionEvent(Set<String> extensions) implements Event {
        public void addExtension(String ext) {
                this.extensions.add(ext);
        }
        public void addExtensions(String... exts) {
        Collections.addAll(this.extensions, exts);
            }
        public void addExtensions(PointerBuffer buf) {
                this.extensions.addAll(StringUtils.unwrap(buf));
            }
        public boolean hasExtension(String ext) {
                return this.extensions.contains(ext);
            }

        @Override
        public Set<String> extensions() {
            return Collections.unmodifiableSet(extensions);
        }
    }

    public record DeviceRejectedEvent(VulkanPhysicalDevice device, String reason) implements Event { }
    public static final class DeviceEvaluatedEvent extends CancellableEvent {
        private final Context ctx;
        private final VulkanPhysicalDevice device;
        private final long score;
        private final boolean bestSoFar;
        private String where, reason;

        public DeviceEvaluatedEvent(Context ctx, VulkanPhysicalDevice device, long score, boolean bestSoFar) {
            this.ctx = ctx;
            this.device = device;
            this.score = score;
            this.bestSoFar = bestSoFar;
        }

        public void cancel(@NotNull String where, @NotNull String reason) {
            this.where = where;
            this.reason = reason;
            setCancelled(true);
        }

        public VulkanPhysicalDevice device() {
            return device;
        }

        public long score() {
            return score;
        }

        public boolean bestSoFar() {
            return bestSoFar;
        }

        /**
         * Warning: this method is an internal used for logging purposes and should not be accessed outside VulkanRenderDevice.
         * @return Where the event was canceled
         */
        public String getWhere() {
            return this.where;
        }

        /**
         * Warning: this method is an internal used for logging purposes and should not be accessed outside VulkanRenderDevice.
         * @return Why the event was canceled
         */
        public String getReason() {
            return this.reason;
        }

        /**
         * Warning: calling this method manually will result in a crash. To cancel the event use the cancel method.
         * @param cancelled Whether the event should be canceled
         */
        @Override
        public void setCancelled(boolean cancelled) {
            if (where == null || reason == null) {
                ctx.throwException(new IllegalAccessError("Method setCancelled on DeviceEvaluatedEvent should not be manually called. Use the cancel method " +
                                "and provide the required parameters"), "DeviceEvaluated Vulkan Event");
            }
            super.setCancelled(cancelled);
        }
    }
    public record DeviceChosenEvent(VulkanPhysicalDevice device, long finalScore) implements Event { }

    /** Swapchain **/
    public record SwapchainCreateEvent(VulkanSwapchain swapchain, VulkanSurface surface, VSyncMode vsync) implements Event { }
    public record SwapchainRecreatedEvent(VulkanSwapchain swapchain, VulkanSurface surface, VSyncMode vsync) implements Event { }
    public record SwapchainDestryoedEvent(VulkanSwapchain swapchain, VulkanSurface surface) implements Event { }
    public static final class SwapchainChoosePresentMode implements Event {
        private final Context ctx;

        private final IntBuffer pModes;
        private final VSyncMode chosen;

        private VSyncMode override = null;
        private String setter;

        public SwapchainChoosePresentMode(Context ctx, IntBuffer pModes, VSyncMode chosen) {
            this.ctx = ctx;
            this.pModes = pModes;
            this.chosen = chosen;
        }

        public IntBuffer getPresentModes() {
            return pModes;
        }

        public VSyncMode getChosenPresentMode() {
            return chosen;
        }

        public void overrideMode(@NotNull String setter, VSyncMode presentMode) {
            if (this.setter != null) {
                ctx.throwException(new IllegalStateException("Present mode was already overriden by " + this.setter +
                        " and it can not be replaced"), "SwapchainChoosePresentMode Vulkan Event");
            }
            this.setter = setter;
            this.override = presentMode;
        }

        public VSyncMode getOverriden() {
            return override;
        }
    }
}