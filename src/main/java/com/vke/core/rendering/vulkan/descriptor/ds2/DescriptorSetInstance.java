package com.vke.core.rendering.vulkan.descriptor.ds2;

import com.vke.api.rendering.FrameCounter;
import com.vke.api.rendering.abstraction.renderer.enums.buffer.BufferUsage;
import com.vke.api.rendering.vulkan.descriptors.DescriptorType;
import com.vke.api.rendering.vulkan.descriptors.bindings.*;
import com.vke.api.rendering.vulkan.descriptors.info.BindingLayout;
import com.vke.api.rendering.vulkan.descriptors.info.DescriptorSetLayout;
import com.vke.api.rendering.vulkan.descriptors.sets.DescriptorSet;
import com.vke.core.rendering.vulkan.buffers.MappedBuffer;
import com.vke.core.rendering.vulkan.buffers.MappedGpuRingBuffer;
import com.vke.core.rendering.vulkan.descriptor.CompiledDescriptorSetLayout;
import com.vke.core.rendering.vulkan.descriptor.DescriptorAllocator;
import com.vke.core.rendering.vulkan.descriptor.DynamicDescriptorAllocator;
import com.vke.core.rendering.vulkan.descriptor.SharedBufferHandler;
import com.vke.core.rendering.vulkan.device.VulkanRenderDevice;
import com.vke.core.rendering.vulkan.pbr.VulkanMaterialManager;
import com.vke.core.rendering.vulkan.service.VulkanRenderSystem;
import com.vke.utils.Utils;
import com.vke.utils.io.Disposable;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.Nullable;

import java.util.*;

public class DescriptorSetInstance implements Disposable {
    public final SortedSet<DescriptorBinding> bindings = new TreeSet<>(Comparator.comparingInt(d -> d.layout.binding));
    private final DescriptorSet[] setObjects;
    private final int set;
    private final CompiledDescriptorSetLayout compiledLayout;
    private final FrameCounter fc;
    private final VulkanRenderSystem ctx;
    private final DynamicDescriptorAllocator dynAlloc;

    private final LinkedList<DescriptorSet> readySets = new LinkedList<>();
    private final ArrayList<UsedSet> usedSets = new ArrayList<>();

    private DescriptorSet overrideNextSet;

    public DescriptorSetInstance(VulkanRenderSystem ctx, DescriptorAllocator alloc, DynamicDescriptorAllocator dynAlloc,
                                 DescriptorSetLayout setLayout, FrameCounter fc, int set) {
        this.fc = fc;
        this.set = set;
        this.setObjects = new DescriptorSet[fc.framesInFlight()];
        this.ctx = ctx;
        this.dynAlloc = dynAlloc;

        this.compiledLayout = new CompiledDescriptorSetLayout(ctx, setLayout, null);

        //TODO: Sort this here and put into linked map or sth so its a LOT faster
        setLayout.bindings.forEach(bindingLayout -> {
            DescriptorBinding binding = createDescriptorBinding(bindingLayout);
            bindings.add(binding);
        });

        for (int i = 0; i < fc.framesInFlight(); i++) {
            setObjects[i] = new DescriptorSet(alloc.allocate(this.compiledLayout));
        }
    }

    public DescriptorSet getSet() {
        return getSet(false);
    }

    public DescriptorSet getSet(boolean resetOverride) {
        if (overrideNextSet != null) {
            var temp = overrideNextSet;

            if (resetOverride) {
                usedSets.add(new UsedSet(overrideNextSet, fc.framesInFlight()));
                overrideNextSet = null;
            }

            return temp;
        } else {
            return setObjects[fc.currentIndex()];
        }
    }

    public DescriptorSet[] getAllSets() { return this.setObjects; }

    public int set() { return this.set; }

    public CompiledDescriptorSetLayout getCompiledLayout() {
        return this.compiledLayout;
    }

    public void onNewFrame() {
        usedSets.removeIf((usedSet) -> {
            usedSet.framesLeft--;

            if (usedSet.framesLeft == 0) {
                this.readySets.add(usedSet.set);
                return true;
            }
            return false;
        });
    }

    public void requestNewDescriptorSet() {
        if (readySets.isEmpty()) {
            this.overrideNextSet = dynAlloc.allocate(compiledLayout);
        } else {
            this.overrideNextSet = readySets.pop();
        }
    }

    @Override
    public void free() {
        this.compiledLayout.free();
        for (DescriptorBinding binding : bindings) {
            binding.free();
        }
    }

    public DescriptorBinding createDescriptorBinding(BindingLayout layout) {
        return switch (layout.type) {
            case UNIFORM_BUFFER, STORAGE_BUFFER, UNIFORM_BUFFER_DYNAMIC, STORAGE_BUFFER_DYNAMIC -> {
                var buffer = generateBuffer(ctx, layout);

                if (buffer == null) throw new RuntimeException("Failed to create buffer while making descriptor bindings!");

                yield new BufferBinding(layout, buffer, layout.typeLayout.size, layout.packingType, layout.multiWrite);
            }
            case COMBINED_IMAGE_SAMPLER -> new CombinedImageSamplerBinding(layout);
            case SAMPLED_IMAGE -> new SampledImageBinding(layout);
            case STORAGE_IMAGE -> new StorageImageBinding(layout);
            case SAMPLER -> new SamplerBinding(layout);
            case ACCELERATION_STRUCTURE -> throw new UnsupportedOperationException("Acceleration structures not implemented!"); // TO DO: implement this
            //                                                                                                                      no -v22
            //                                                                                                                      yes -v22 today 6.12.26
        };
    }

    public static MappedBuffer generateBuffer(VulkanRenderSystem ctx, BindingLayout layout) {
        return generateBuffer(ctx, layout, true, false);
    }

    public static MappedBuffer generateBuffer(VulkanRenderSystem ctx, BindingLayout layout, boolean test, boolean remake) {
        if (test && SharedBufferHandler.BUFFERS.containsKey(layout.name)) {
            MappedBuffer buf = SharedBufferHandler.BUFFERS.get(layout.name);
            if (buf == null || remake) {
                SharedBufferHandler.BUFFERS.put(layout.name, generateBuffer(ctx, layout, false, remake));
            }

            return SharedBufferHandler.BUFFERS.get(layout.name);
        }

        BufferUsage usage = (layout.type == DescriptorType.UNIFORM_BUFFER || layout.type == DescriptorType.UNIFORM_BUFFER_DYNAMIC) ? BufferUsage.Bits.UBO.into() : BufferUsage.Bits.SSBO.into();
        int framesInFlight = ctx.renderer().getFrameCounter().framesInFlight();

        if (layout.staticBuffer) {
            return new MappedBuffer(ctx, layout.typeLayout.size, usage);
        } else {
            long alignOrSmth = Utils.alignUpFast(layout.typeLayout.size, getAlign(ctx.device(), layout));
            return new MappedGpuRingBuffer(ctx, alignOrSmth, framesInFlight * layout.multiWrite, usage);
        }
    }

    public static long getAlign(VulkanRenderDevice device, BindingLayout layout) {
        return layout.type == DescriptorType.UNIFORM_BUFFER || layout.type == DescriptorType.UNIFORM_BUFFER_DYNAMIC
                ? device.capabilities().minUboAlign
                : device.capabilities().minSSBOAlign;
    }

    public @Nullable DescriptorBinding searchBinding(String name) {
        for (DescriptorBinding binding : bindings) {
            if (Objects.equals(name, binding.layout.name)) {
                return binding;
            }
        }
        return null;
    }

    public static class UsedSet {
        public final DescriptorSet set;
        public int framesLeft;

        public UsedSet(DescriptorSet set, int framesLeft) {
            this.set = set;
            this.framesLeft = framesLeft;
        }
    }
}
