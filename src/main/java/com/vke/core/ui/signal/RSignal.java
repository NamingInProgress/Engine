package com.vke.core.ui.signal;

import com.vke.core.ui.vdom.Binding;
import com.vke.utils.types.Into;

import java.util.function.Function;

public interface RSignal<T> extends Into<Binding<T>> {
    T get();

    /**
     * Creates a derived signal which is begin updated by the parent signal (<code>this</code>)
     * @param mapper the function to apply
     * @return the derived signal
     * @param <U> The new type
     */
    <U> RSignal<U> map(Function<T, U> mapper);

    /**
     * Subscribes to the current signal. The subscriber gets notified of any incoming changes.
     * @param subscriber the guy who gets the notification
     * @return a handle to cancel your subscription
     */
    Subscription subscribe(Subscriber<T> subscriber);

    @Override
    default Binding<T> into() {
        return Binding.of(this);
    }
}
