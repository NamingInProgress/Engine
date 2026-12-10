package com.vke.core.input.mouse;

import com.vke.api.event2.EventBus;
import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.window2.Action;
import com.vke.core.VKEngine;
import com.vke.core.input.PressableState;
import com.vke.core.services2.Services;
import com.vke.core.window2.WindowEvents;

import java.util.concurrent.CopyOnWriteArrayList;

public class MouseInputImpl implements MouseInput, EventListener {
    private final VKEngine engine;
    private final MousePositionState positionState;
    private final MouseScrollState scrollState;
    private final MouseButtonState[] buttonStates;

    private final CopyOnWriteArrayList<ButtonListener> buttonListeners;

    public MouseInputImpl(VKEngine engine) {
        this.engine = engine;
        this.positionState = new MousePositionState();
        this.scrollState = new MouseScrollState();

        Button[] buttons = Button.values();
        this.buttonStates = new MouseButtonState[buttons.length];
        for (int i = 0; i < buttonStates.length; i++) {
            buttonStates[i] = new MouseButtonState();
        }

        this.buttonListeners = new CopyOnWriteArrayList<>();

        EventBus bus = engine.service(Services.EVENT_BUS);
        bus.register(this);
    }

    @SubscribeEvent
    public void onMouseMove(WindowEvents.WindowMouseMoveEvent e) {
        // TODO: Fucking obliterate this shit when i redo vulkan
        positionState.setXY(e.x, e.window.getHeight() - e.y);
    }

    @SubscribeEvent
    public void onMouseClick(WindowEvents.WindowMouseClickedEvent e) {
        if (e.action == Action.Press) {
            onPress(e.button);
        } else if (e.action == Action.Release) {
            onRelease(e.button);
        }
    }

    @SubscribeEvent
    public void onMouseScroll(WindowEvents.WindowMouseScrollEvent e) {
        scrollState.setDxDy(e.dx, e.dy);
    }

    @Override
    public void preFrame() {
        for (MouseButtonState buttonState : buttonStates) {
            buttonState.onFrame();
        }
        scrollState.onFrame();
        positionState.onFrame();
    }

    @Override
    public MousePositionState position() {
        return positionState;
    }

    @Override
    public MouseScrollState scroll() {
        return scrollState;
    }

    @Override
    public PressableState button(Button button) {
        return this.buttonStates[button.ordinal()];
    }

    @Override
    public void onPress(Button button) {
        buttonListeners.forEach(l -> l.onPress(button));
        this.button(button).requestState(PressableState.RequestableState.JustPressed);
    }

    @Override
    public void onRelease(Button button) {
        buttonListeners.forEach(l -> l.onRelease(button));
        this.button(button).requestState(PressableState.RequestableState.JustReleased);
    }
}
