package com.vke.core.event2.service;

import com.vke.api.event2.Event;
import com.vke.api.event2.EventBus;
import com.vke.api.event2.EventListener;
import com.vke.api.event2.RecyclableEvent;
import com.vke.api.services2.ServiceAPI;
import com.vke.api.services2.ServiceImpl;

public class EventBusAPI extends ServiceAPI implements EventBus {
    public EventBusAPI(ServiceImpl baseImpl) {
        super(baseImpl.getId(), baseImpl);
    }

    private EventBus getImpl() {
        return getImplementation();
    }

    @Override
    public void register(EventListener listener) {
        getImpl().register(listener);
    }

    @Override
    public void remove(EventListener listener) {
        getImpl().remove(listener);
    }

    @Override
    public boolean fire(Event event) {
        return getImpl().fire(event);
    }

    @Override
    public boolean fire(Class<? extends RecyclableEvent> clazz, Object... args) {
        return getImpl().fire(clazz, args);
    }
}
