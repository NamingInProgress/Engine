package com.vke.api.event2;

public interface RecyclableEvent extends Event {
    void apply(Object... args);
}
