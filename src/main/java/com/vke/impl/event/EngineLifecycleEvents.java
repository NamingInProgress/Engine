package com.vke.impl.event;

import com.vke.api.event2.Event;

public class EngineLifecycleEvents {

    /**
     *  This event is VERY early in the engine lifecycle, which means basically nothing is initialized.
     */
    public static class EngineReadyEvent implements Event { }

    public static class PropertiesReadyEvent implements Event { }

    /**
     *  This event is VERY late in the engine
     */
    public static class EngineCloseEvent implements Event { }

}
