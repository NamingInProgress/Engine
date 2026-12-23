package com.vke.core.ui.vdom.animation;

import java.util.concurrent.ConcurrentLinkedQueue;

public class Animator {
    private final ConcurrentLinkedQueue<Animation<?>> animations;

    public Animator() {
        animations = new ConcurrentLinkedQueue<>();
    }

    public void queueAnimation(Animation<?> anim) {
        animations.add(anim);
        anim.start();
    }

    public void tick() {
        animations.removeIf(Animation::tick);
    }

    public void cancelAnimation(Animation<?> anim) {
        anim.cancel();
        animations.remove(anim);
    }
}
