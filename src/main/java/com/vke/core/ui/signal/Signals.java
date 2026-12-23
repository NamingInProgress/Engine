package com.vke.core.ui.signal;

import java.util.Objects;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.Function;

public class Signals {
    public static <T> RWSignal<T> rw(T initial) {
        return new RootRWSignal<>(initial);
    }

    public static class RootRWSignal<T> implements RWSignal<T> {
        private final ConcurrentLinkedQueue<Subscriber<T>> subscribers = new ConcurrentLinkedQueue<>();
        private volatile T value;

        public RootRWSignal(T value) {
            this.value = value;
        }

        @Override
        public void set(T value) {
            T oldValue = this.value;
            if (Objects.equals(value, oldValue)) {
                return;
            }
            this.value = value;
            for (Subscriber<T> subscriber : subscribers) {
                subscriber.onValueChanged(oldValue, value);
            }
        }

        @Override
        public T get() {
            return value;
        }

        @Override
        public <U> RSignal<U> map(Function<T, U> mapper) {
            return new MappedRSignal<>(this, mapper);
        }

        @Override
        public Subscription subscribe(Subscriber<T> subscriber) {
            subscribers.add(subscriber);
            return () -> subscribers.remove(subscriber);
        }
    }

    public static class MappedRSignal<T, U> implements RSignal<U> {
        private final RSignal<T> parent;
        private final Function<T, U> mapper;
        private final ConcurrentLinkedQueue<Subscriber<U>> subscribers = new ConcurrentLinkedQueue<>();

        private Subscription parentSubscription;
        private volatile U cached;

        public MappedRSignal(RSignal<T> parent, Function<T, U> mapper) {
            this.parent = parent;
            this.mapper = mapper;
        }

        @Override
        public U get() {
            if (parentSubscription != null) {
                return cached;
            }
            return mapper.apply(parent.get());
        }

        @Override
        public <X> RSignal<X> map(Function<U, X> mapper) {
            return new MappedRSignal<>(this, mapper);
        }

        @Override
        public synchronized Subscription subscribe(Subscriber<U> subscriber) {
            if (parentSubscription == null) {
                cached = mapper.apply(parent.get());
                parentSubscription = parent.subscribe((_, newValue) -> {
                    propagate(newValue);
                });
            }
            subscribers.add(subscriber);
            return () -> {
                unsubscribe(subscriber);
            };
        }

        private void propagate(T newParentValue) {
            U oldValue = cached;
            U newValue = mapper.apply(newParentValue);
            if (Objects.equals(oldValue, newValue)) {
                return;
            }
            cached = newValue;
            for (Subscriber<U> subscriber : subscribers) {
                subscriber.onValueChanged(oldValue, newValue);
            }
        }

        private synchronized void unsubscribe(Subscriber<U> subscriber) {
            subscribers.remove(subscriber);
            if (subscribers.isEmpty() && parentSubscription != null) {
                parentSubscription.discard();
                parentSubscription = null;
            }
        }
    }
}
