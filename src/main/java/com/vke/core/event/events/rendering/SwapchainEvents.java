package com.vke.core.event.events.rendering;

import com.vke.api.event2.Event;

public class SwapchainEvents {

    public static class PreDestroy implements Event {}
    public static class Destroyed implements Event {}

    public static class PreCreate implements Event {}
    public static class Created implements Event {}

    public static class PreRecreate implements Event {}
    public static class Recreated implements Event {}

}
