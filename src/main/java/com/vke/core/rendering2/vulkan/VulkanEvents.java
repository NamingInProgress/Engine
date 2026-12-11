package com.vke.core.rendering2.vulkan;

import com.vke.api.event2.Event;
import com.vke.core.Context;
import com.vke.utils.StringUtils;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.lwjgl.PointerBuffer;
import org.lwjgl.vulkan.VkAllocationCallbacks;

import java.util.Collections;
import java.util.Set;

public class VulkanEvents {
    public static final class InstanceExtensionCollectionEvent implements Event {
        private final Set<String> extensions;

        public InstanceExtensionCollectionEvent(Set<String> extensions) {
            this.extensions = extensions;
        }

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

        public void removeExtension(String ext) {
            this.extensions.remove(ext);
        }
    }
    public static final class ValidationLayersCollectionEvent implements Event {
        private final Set<String> layers;

        public ValidationLayersCollectionEvent(Set<String> layers) {
            this.layers = layers;
        }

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

        public void removeLayer(String ext) {
            this.layers.remove(ext);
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
         * @param setter - The caller of this method, to be used if another setter tries to call this method.
         * @param c - The VkAllocationCallbacks structure to be used.
         */
        public void setCallbacks(@NotNull String setter, @Nullable VkAllocationCallbacks c) {
            if (callbacks != null) {
                ctx.throwException(new IllegalStateException("VkAllocationCallbacks have already been set by " + this.setter + " and so they can not be replaced"), "PreInstanceCreated Vulkan Event");
            }
            this.callbacks = c;
            this.setter = setter;
        }

        public VkAllocationCallbacks getCallbacks() {
            return this.callbacks;
        }
    }
}