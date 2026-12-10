package com.vke.api.event2;

import com.vke.api.services2.Service;

import java.lang.invoke.MethodHandle;
import java.util.Objects;

public interface EventBus extends Service {
    void register(EventListener listener);
    void remove(EventListener listener);

    /**
     * Fires the given event
     * @param event - The event to fire
     * @return - Boolean, true if the event was canceled
     */
    boolean fire(Event event);
    boolean fire(Class<? extends RecyclableEvent> clazz, Object... args);

    record CallableHandler(EventListener instance, int priority, MethodHandle methodHandle) {
        @Override
        public boolean equals(Object o) {
            if (o == null || getClass() != o.getClass()) return false;
            CallableHandler that = (CallableHandler) o;
            return Objects.equals(instance, that.instance);
        }

        @Override
        public int hashCode() {
            return Objects.hashCode(instance);
        }
    }
}
