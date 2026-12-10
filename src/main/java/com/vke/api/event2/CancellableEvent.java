package com.vke.api.event2;

import com.vke.utils.types.AbstractSingleValueGetterSetterClass;

public class CancellableEvent extends AbstractSingleValueGetterSetterClass<Boolean> implements Event {
    public void setCancelled(boolean cancelled) {
        setSingleValue(cancelled);
    }

    public boolean isCancelled() {
        return getSingleValue();
    }
}
