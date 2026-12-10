package com.vke.core.event2.service;

import com.vke.api.event2.*;
import com.vke.api.event2.EventListener;
import com.vke.api.logger.LogLevel;
import com.vke.api.logger.Logger;
import com.vke.api.services2.ServiceImpl;
import com.vke.core.VKEngine;
import com.vke.core.VkeProperties;
import com.vke.core.logger.LoggerFactory;
import com.vke.core.services2.Services;
import com.vke.impl.event.EngineLifecycleEvents;
import com.vke.utils.ReflectUtils;

import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.util.*;

public class EventBusImpl extends ServiceImpl implements EventBus, EventListener {

    private static final String HERE = "EventBus";

    private final Map<Class<? extends Event>, ArrayList<CallableHandler>> handlers = new IdentityHashMap<>();
    private final Map<Class<? extends RecyclableEvent>, LinkedList<RecyclableEvent>> recyclable = new IdentityHashMap<>();

    private final Logger LOGGER = LoggerFactory.get("Event Bus");

    public EventBusImpl(VKEngine engine) {
        super(Services.EVENT_BUS, engine);
    }

    @SubscribeEvent
    public void onPropertiesReady(EngineLifecycleEvents.PropertiesReadyEvent ev) {
        if (VkeProperties.eventBusTraceLogger(engine)) {
            LOGGER.minimumLogLevel(LogLevel.TRACE);
        }
    }

    @Override
    public void register(EventListener listener) {
        List<Method> subscribers = ReflectUtils.getAnnotatedMethods(listener.getClass(), SubscribeEvent.class);

        LOGGER.trace("Registering event listener (class: %s, object: %s)", listener.getClass().getSimpleName(), listener);

        for (Method subscriber : subscribers) {
            Class<?>[] params = subscriber.getParameterTypes();

            if (params.length != 1) {
                engine.throwException(new RuntimeException("Found method (%s) annotated with @SubscribeEvent but with more/less than 1 parameter!".formatted(subscriber.getName())), HERE);
            }

            if (Event.class.isAssignableFrom(params[0])) {
                SubscribeEvent annot = subscriber.getAnnotation(SubscribeEvent.class);
                int priority = annot.priority();

                @SuppressWarnings("unchecked")
                Class<? extends Event> clazz = (Class<? extends Event>) params[0];
                ArrayList<CallableHandler> listeners = handlers.computeIfAbsent(clazz, _ -> new ArrayList<>());

                try {
                    listeners.add(new CallableHandler(listener, priority, ReflectUtils.asMethodHandle(subscriber)));
                    LOGGER.trace("\tRegistered event listener for event %s on class %s", clazz.getSimpleName(), listener.getClass().getSimpleName());
                } catch (IllegalAccessException e) {
                    engine.throwException(e, HERE);
                }

                listeners.sort(Comparator.comparingInt(CallableHandler::priority));
            } else {
                engine.throwException(new IllegalArgumentException("The provided argument in method %s is not a valid event".formatted(subscriber.getName())), HERE);
            }
        }


    }

    @Override
    public void remove(EventListener listener) {
        List<Method> subscribers = ReflectUtils.getAnnotatedMethods(listener.getClass(), SubscribeEvent.class);

        LOGGER.trace("Removing event listener (class: %s, object: %s)", listener.getClass().getSimpleName(), listener);

        for (Method subscriber : subscribers) {
            Class<?>[] params = subscriber.getParameterTypes();

            if (params.length != 1) {
                engine.throwException(new RuntimeException("Found method (%s) annotated with @SubscribeEvent but with more/les than 1 parameter!".formatted(subscriber.getName())), HERE);
            }

            if (Event.class.isAssignableFrom(params[0])) {
                @SuppressWarnings("unchecked")
                Class<? extends Event> eventClass = (Class<? extends Event>) params[0];
                handlers.getOrDefault(eventClass, new ArrayList<>())
                        .remove(new CallableHandler(listener, 0, null));
                LOGGER.trace("\tRemovied event listener for event %s on class %s", eventClass.getSimpleName(), listener.getClass().getSimpleName());
            } else {
                engine.throwException(new IllegalArgumentException("The provided argument in method %s is not a valid event".formatted(subscriber.getName())), HERE);
            }
        }
    }

    @Override
    public boolean fire(Class<? extends RecyclableEvent> clazz, Object... args) {
        var cache = recyclable.computeIfAbsent(clazz, _ -> new LinkedList<>());

        if (cache.isEmpty()) {
            try {
                RecyclableEvent ev = clazz.getDeclaredConstructor().newInstance();
                cache.add(ev);
            } catch (InvocationTargetException | InstantiationException | IllegalAccessException e) {
                throw new RuntimeException(e);
            } catch (NoSuchMethodException e) {
                engine.throwException(new RuntimeException("Failed to find valid constructor for RecyclableEvent " + clazz + ". Make sure it has a no-arg constructor"), HERE);
            }
        }

        RecyclableEvent ev = cache.removeFirst();
        ev.apply(args);

        return fire(ev);
    }

    @Override
    public boolean fire(Event event) {
        boolean result = internalFire(event);

        if (event instanceof RecyclableEvent re) {
            recyclable.computeIfAbsent(re.getClass(), _ -> new LinkedList<>()).add(re);
        }

        return result;
    }

    private boolean internalFire(Event event) {
        for (CallableHandler ch : handlers.computeIfAbsent(event.getClass(), _ -> new ArrayList<>())) {
            try {
                ch.methodHandle().invoke(ch.instance(), event);
            } catch (Throwable e) {
                engine.throwException(e, HERE);
            }
        }

        return event instanceof CancellableEvent ce && ce.isCancelled();
    }

    @Override
    protected void onInitialize() {
        register(this);
    }

    @Override
    public List<String> dependencies() {
        return List.of();
    }

    @Override
    public void free() {

    }
}
