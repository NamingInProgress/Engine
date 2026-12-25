package com.vke.core.rendering2.vulkan.device;

import com.vke.core.Context;
import com.vke.core.memory.AutoHeapAllocator;
import com.vke.utils.exception.Unreachable;
import com.vke.utils.io.Disposable;
import org.lwjgl.system.MemoryStack;
import org.lwjgl.system.MemoryUtil;
import org.lwjgl.system.Struct;
import org.lwjgl.vulkan.*;

import java.lang.reflect.Constructor;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Modifier;
import java.nio.ByteBuffer;
import java.util.HashMap;
import java.util.Map;
import java.util.function.BiConsumer;
import java.util.function.Function;

public class VulkanDeviceFeatures implements Disposable {

    private static VulkanDeviceFeatures instance;

    public static VulkanDeviceFeatures getInstance(Context ctx) {
        if (instance == null) {
            instance = new VulkanDeviceFeatures(ctx);
            instance.setup();
        }
        return instance;
    }

    private final Context ctx;

    private final AutoHeapAllocator alloc;
    private final VkPhysicalDeviceFeatures2 base;
    private final HashMap<Class<? extends Struct<?>>, Object> structures = new HashMap<>();

    private boolean closed;

    private VulkanDeviceFeatures(Context ctx) {
        this.ctx = ctx;
        this.alloc = new AutoHeapAllocator();
        this.base = pNext(VkPhysicalDeviceFeatures2.class);

        this.setup();
    }

    public long base() {
        return this.base.address();
    }

    @SuppressWarnings("unchecked")
    public <T extends Struct<T>> T pNext(Class<T> clazz, BiConsumer<VkPhysicalDeviceFeatures2, T> pNext, Function<AutoHeapAllocator, T> creator) {
        T a = (T) structures.get(clazz);
        if (a == null) {
            a = creator.apply(alloc);
            structures.put(clazz, a);
            pNext.accept(base, a);
        }
        return a;
    }

    public <T extends Struct<T>> T pNext(Class<T> clazz) {
        T a = (T) structures.get(clazz);
        if (a == null) {
            try {
                int sizeof = clazz.getDeclaredField("SIZEOF").getInt(null);
                int alignof = clazz.getDeclaredField("ALIGNOF").getInt(null);
                int pNextOffset = clazz.getDeclaredField("PNEXT").getInt(null);
                Constructor<T> constr = clazz.getDeclaredConstructor(ByteBuffer.class);

                a = alloc.callocStruct(alignof, sizeof, (bb) -> {
                    try {
                        return constr.newInstance(bb);
                    } catch (InstantiationException | IllegalAccessException | InvocationTargetException e) {
                        ctx.throwException(e, "VulkanDeviceFeatures#pNext#callocStruct");
                        throw new Unreachable();
                    }
                });

                var stypedefault = clazz.getDeclaredMethod("sType$Default");
                stypedefault.invoke(a);

                structures.put(clazz, a);
                if (base == null) return a;

                long originalPNext = base.pNext();
                if (originalPNext == MemoryUtil.NULL) {
                    base.pNext(a.address());
                } else {
                    MemoryUtil.memPutAddress(a.address() + pNextOffset, base.pNext());
                    base.pNext(a.address());
                }
            } catch (NoSuchFieldException | IllegalAccessException | NoSuchMethodException | InvocationTargetException e) {
                ctx.throwException(e, "VulkanDeviceFeatures#pNext");
                throw new Unreachable();
            }
        }
        return a;
    }

    public void setup() {
        VkPhysicalDeviceVulkan12Features f12 = pNext(VkPhysicalDeviceVulkan12Features.class);
        VkPhysicalDeviceVulkan13Features f13 = pNext(VkPhysicalDeviceVulkan13Features.class);
        VkPhysicalDeviceExtendedDynamicStateFeaturesEXT dynF = pNext(VkPhysicalDeviceExtendedDynamicStateFeaturesEXT.class);

        base.features().wideLines(true);
        base.features().fillModeNonSolid(true);

        f12.timelineSemaphore(true);
        f12.bufferDeviceAddress(true);
        f12.descriptorIndexing(true);
        f12.runtimeDescriptorArray(true);
        f12.descriptorBindingPartiallyBound(true);
        f12.shaderSampledImageArrayNonUniformIndexing(true);
        f12.descriptorBindingSampledImageUpdateAfterBind(true);
        f12.descriptorBindingUpdateUnusedWhilePending(true);

        f13.synchronization2(true);
        f13.dynamicRendering(true);

        dynF.extendedDynamicState(true);
    }

    public boolean supports(VulkanPhysicalDevice vpd) {
        try (MemoryStack stack = MemoryStack.stackPush()) {
            VkPhysicalDeviceFeatures2 queryBase = VkPhysicalDeviceFeatures2.calloc(stack)
                    .sType$Default();

            Map<Integer, Struct<?>> queriedByType = new HashMap<>();
            queriedByType.put(queryBase.sType(), queryBase);

            Struct<?> prevStruct = queryBase;

            for (Object raw : structures.values()) {
                if (!(raw instanceof Struct<?> reqStruct)) {
                    continue;
                }
                int sType = readSType(reqStruct);
                Struct<?> queryStruct = allocateQueryStruct(reqStruct, stack);
                writeSType(queryStruct, sType);

                linkNext(prevStruct, queryStruct.address());
                prevStruct = queryStruct;
                queriedByType.put(sType, queryStruct);
            }

            VK14.vkGetPhysicalDeviceFeatures2(vpd.getDevice(), queryBase);

            if (!allRequestedFeaturesSupported(base.features(), queryBase.features())) {
                return false;
            }

            for (Object raw : structures.values()) {
                if (!(raw instanceof Struct<?> reqStruct)) {
                    continue;
                }
                int sType = readSType(reqStruct);
                Struct<?> actualStruct = queriedByType.get(sType);
                if (actualStruct == null || !allRequestedFeaturesSupported(reqStruct, actualStruct)) {
                    return false;
                }
            }

            return true;
        }
    }

    private boolean allRequestedFeaturesSupported(Struct<?> requested, Struct<?> supported) {
        for (Method m : requested.getClass().getDeclaredMethods()) {
            if (m.getParameterCount() != 0 || Modifier.isStatic(m.getModifiers())) {
                continue;
            }
            String name = m.getName();
            if (name.equals("sType") || name.equals("pNext") || name.equals("sizeof") || name.equals("address")) {
                continue;
            }

            Class<?> ret = m.getReturnType();
            if (ret == boolean.class) {
                boolean want = (boolean) invokeUnchecked(m, requested);
                if (want) {
                    boolean have = (boolean) invokeUnchecked(m, supported);
                    if (!have) {
                        return false;
                    }
                }
            } else if (ret == int.class) {
                int want = (int) invokeUnchecked(m, requested);
                if (want != VK14.VK_FALSE) {
                    int have = (int) invokeUnchecked(m, supported);
                    if (have == VK14.VK_FALSE) {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private Struct<?> allocateQueryStruct(Struct<?> template, MemoryStack stack) {
        int sizeof;
        try {
            sizeof = template.getClass().getField("SIZEOF").getInt(null);
        } catch (ReflectiveOperationException e) {
            ctx.throwException(new IllegalStateException("Missing SIZEOF on " + template.getClass().getName(), e), "VulkanDeviceFeatures");
            throw new Unreachable();
        }
        ByteBuffer buf = stack.calloc(sizeof);
        try {
            return template.getClass().getConstructor(ByteBuffer.class).newInstance(buf);
        } catch (ReflectiveOperationException e) {
            ctx.throwException(new IllegalStateException("Cannot instantiate " + template.getClass().getName(), e), "VulkanDeviceFeatures");
            throw new Unreachable();
        }
    }

    private int readSType(Struct<?> struct) {
        return (int) invokeUnchecked(findMethod(struct.getClass(), "sType"), struct);
    }

    private void writeSType(Struct<?> struct, int sType) {
        invokeUnchecked(findMethod(struct.getClass(), "sType", int.class), struct, sType);
    }

    private void linkNext(Struct<?> struct, long nextAddress) {
        invokeUnchecked(findMethod(struct.getClass(), "pNext", long.class), struct, nextAddress);
    }

    private Method findMethod(Class<?> type, String name, Class<?>... params) {
        try {
            return type.getMethod(name, params);
        } catch (NoSuchMethodException e) {
            ctx.throwException(new IllegalStateException("Missing method " + name + " on " + type.getName(), e), "VulkanDeviceFeatures");
            throw new Unreachable();
        }
    }

    private Object invokeUnchecked(Method m, Object target, Object... args) {
        try {
            m.setAccessible(true);
            return m.invoke(target, args);
        } catch (ReflectiveOperationException e) {
            ctx.throwException(new IllegalStateException("Failed invoking " + m.getName(), e), "VulkanDeviceFeatures");
            throw new Unreachable();
        }
    }

    public boolean isClosed() {
        return this.closed;
    }

    @Override
    public void free() {
        closed = true;
        alloc.close();
    }
}
