package com.vke.core.input.keyboard;

import com.vke.api.event2.EventBus;
import com.vke.api.event2.EventListener;
import com.vke.api.event2.SubscribeEvent;
import com.vke.api.framable.Framable;
import com.vke.api.window2.Action;
import com.vke.core.VKEngine;
import com.vke.core.input.PressableState;
import com.vke.core.services2.Services;
import com.vke.core.window2.WindowEvents;
import org.lwjgl.glfw.GLFW;
import org.lwjgl.glfw.GLFWCharCallback;
import org.lwjgl.glfw.GLFWKeyCallback;

import java.util.HashSet;
import java.util.concurrent.CopyOnWriteArrayList;

public class KeyboardInputImpl implements Framable, KeyboardInput, EventListener {
    private static final int KEY_AMOUNT = Key.values().length;
    private final SingleKeyState[] keyStates;

    private final CopyOnWriteArrayList<KeyListener> listeners;

    private final HashSet<KeyStrokeImpl> keyStrokes;

    public KeyboardInputImpl(VKEngine engine) {
        this.keyStates = new SingleKeyState[KEY_AMOUNT];
        for (int i = 0; i < this.keyStates.length; i++) {
            this.keyStates[i] = new SingleKeyState(Key.values()[i]);
        }
        this.listeners = new CopyOnWriteArrayList<>();

        this.keyStrokes = new HashSet<>();

        EventBus bus = engine.service(Services.EVENT_BUS);
        bus.register(this);
    }

    @SubscribeEvent
    public void onKeyPressed(WindowEvents.WindowKeyEvent e) {
        if (e.action == Action.Press) {
            onPress(e.key);
        } else if (e.action == Action.Release) {
            onRelease(e.key);
        }
    }

    @SubscribeEvent
    public void onCharInput(WindowEvents.WindowCharEvent e) {
        onType(e.codepointUTF32);
    }

    @Override
    public void preFrame() {
        //i cba to make a dirty cache bro
        for (SingleKeyState keyState : keyStates) {
            keyState.onFrame();
        }
        for (KeyStrokeImpl stroke : keyStrokes) {
            stroke.onFrame();
        }
    }

    @Override
    public PressableState key(Key key) {
        return keyStates[key.ordinal()];
    }

    @Override
    public void registerListener(KeyListener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(KeyListener listener) {
        listeners.remove(listener);
    }

    @Override
    public void onType(int codepointUTF32) {
        listeners.forEach(l -> l.onType(codepointUTF32));
    }

    @Override
    public void onPress(Key key) {
        listeners.forEach(l -> l.onPress(key));
        this.key(key).requestState(PressableState.RequestableState.JustPressed);
    }

    @Override
    public void onRelease(Key key) {
        listeners.forEach(l -> l.onRelease(key));
        this.key(key).requestState(PressableState.RequestableState.JustReleased);
    }

    @Override
    public KeyStrokeImpl keyStroke(Key... keys) {
        KeyStrokeImpl stroke = new KeyStrokeImpl(this, keys);
        this.keyStrokes.add(stroke);
        return stroke;
    }
}
