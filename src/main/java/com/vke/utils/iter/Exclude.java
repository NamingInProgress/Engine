package com.vke.utils.iter;

import com.vke.utils.iter.helpers.option.Option;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public class Exclude<T> implements Iter<T> {
    private final Iter<T> parent;
    private final T exclude;

    public Exclude(Iter<T> parent, T exclude) {
        this.parent = parent;
        this.exclude = exclude;
    }

    @Override
    public @NotNull Option<T> next() {
        Option<T> next = parent.next();
        if (next.isSome()) {
            T nextT = next.unwrap();
            if (Objects.equals(nextT, exclude)) {
                return next();
            }
        }
        return next;
    }
}
