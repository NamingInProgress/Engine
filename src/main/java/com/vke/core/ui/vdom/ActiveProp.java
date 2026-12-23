package com.vke.core.ui.vdom;

import com.vke.core.ui.Compositor;
import com.vke.core.ui.signal.RSignal;
import com.vke.core.ui.signal.Subscription;
import com.vke.core.ui.vdom.animation.Animation;
import com.vke.core.ui.vdom.animation.Animator;
import com.vke.core.ui.vdom.animation.Interpolator;
import com.vke.core.ui.vdom.animation.Transition;
import com.vke.core.ui.widgets.Widget;
import com.vke.utils.io.Disposable;

import java.util.function.Consumer;

public class ActiveProp<T> implements Disposable {
    private final Prop<T> prop;
    private final Widget host;

    public Binding<T> binding;
    public T current;
    public T target;

    private Subscription sub;
    private final Consumer<T> cons;

    private Transition transition;
    private Animation<T> currentAnimation;

    public ActiveProp(Prop<T> prop, Consumer<T> cons, Widget host) {
        this.prop = prop;
        this.cons = cons;
        this.host = host;
    }

    public void setTransition(Transition transition) {
        this.transition = transition;
    }

    @SuppressWarnings("unchecked")
    public void bindQ(Binding<?> binding) {
        bind((Binding<T>) binding);
    }

    public void bind(Binding<T> binding) {
        retarget(binding.snapshot(), true);
        if (binding instanceof Binding.Reactive(RSignal<T> signal)) {
            free();
            sub = signal.subscribe((_, newValue) -> {
                retarget(newValue, false);
            });
        }
    }

    private void retarget(T value, boolean snap) {
        boolean animate = !snap && transition != null;
        if (animate) {
            target = value;
            Compositor compositor = host.getCompositor();
            Animator animator = compositor.getAnimator();
            Interpolator<T> interpolator = prop.getInterpolator();
            if (currentAnimation != null && !currentAnimation.hasEnded()) {
                animator.cancelAnimation(currentAnimation);
            }
            Animation<T> animation = new Animation<>(this, interpolator, transition);
            animator.queueAnimation(animation);
            currentAnimation = animation;
        } else {
            setValue(value);
        }
    }

    public void setValue(T value) {
        current = value;
        if (cons != null) {
            cons.accept(value);
        }
        host.onPropChanged(prop);
    }

    @Override
    public void free() {
        if (sub != null) {
            sub.discard();
        }
    }
}
