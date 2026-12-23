package com.vke.utils.iter.helpers.option;

import com.vke.core.color.Color;
import com.vke.core.color.RgbColor;
import com.vke.utils.Utils;
import com.vke.utils.functionalinterface.FaultyFunction;
import com.vke.utils.functionalinterface.FaultySupplier;
import org.jetbrains.annotations.Nullable;

import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.Consumer;
import java.util.function.Function;
import java.util.function.Supplier;

public sealed interface Option<T> permits Some, None {
    None<?> NONE = new None<>();

    static <T> Option<T> some(T some) {
        return new Some<>(some);
    }

    @SuppressWarnings("unchecked")
    static <T> Option<T> none() {
        return (Option<T>) NONE;
    }

    static <T> Option<T> useIf(boolean condition, Supplier<T> value) {
        if (condition) return Option.some(value.get());
        return Option.none();
    }

    static <T> Option<T> useIfNotNull(@Nullable T nullable) {
        if (nullable == null) return Option.none();
        return Option.some(nullable);
    }

    static <T> Option<T> useIfNotFaulty(FaultySupplier<T, ? extends Throwable> value) {
        try {
            return Option.some(value.get());
        } catch (Throwable _) {
            return Option.none();
        }
    }

    boolean isSome();

    default boolean isNone() {
        return !isSome();
    }

    default T unwrap() {
        if (isNone()) throw new IllegalStateException("Unwrapped a None Option!");
        return ((Some<T>) this).val();
    }

    default T unwrapUnchecked() {
        return ((Some<T>) this).val();
    }

    default T expect(String message) {
        if (isNone()) throw new IllegalStateException(message);
        return unwrapUnchecked();
    }

    default T unwrapOr(T defaultValue) {
        if (isNone()) return defaultValue;
        return unwrapUnchecked();
    }

    default T unwrapOrElse(Supplier<T> defaultValue) {
        if (isNone()) return defaultValue.get();
        return unwrapUnchecked();
    }

    default  <E extends Throwable> T unwrapOrThrow(E t) throws E {
        if (isNone()) throw t;
        return unwrapUnchecked();
    }

    default T unwrapOrPanic(Throwable t) {
        if (isNone()) throw new RuntimeException(t);
        return unwrapUnchecked();
    }

    default void inspect(Consumer<T> inspector) {
        if (isSome()) inspector.accept(unwrapUnchecked());
    }

    default  <R> Option<R> map(Function<T, R> mapper) {
        if (isNone()) return Option.none();
        return Option.some(mapper.apply(unwrapUnchecked()));
    }

    default  <R, E extends Throwable> Option<R> faultyMap(FaultyFunction<T, R, E> mapper) throws E {
        if (isNone()) return Option.none();
        return Option.some(mapper.apply(unwrapUnchecked()));
    }

    default  <R> R mapOr(R defaultValue, Function<T, R> mapper) {
        if (isNone()) return defaultValue;
        return mapper.apply(unwrapUnchecked());
    }

    default  <R> R mapOrElse(Supplier<R> defaultValue, Function<T, R> mapper) {
        if (isNone()) return defaultValue.get();
        return mapper.apply(unwrapUnchecked());
    }

    @SuppressWarnings("unchecked")
    default  <O, R> Option<R> flatMap(Function<O, R> mapper) {
        if (isNone()) return Option.none();
        T t = unwrap();
        if (t instanceof Option<?> unknown) {
            Option<O> opt = (Option<O>) unknown;
            if (opt.isNone()) return Option.none();
            O o = opt.unwrap();
            return Option.some(mapper.apply(o));
        }
        return Option.none();
    }

    @SuppressWarnings("unchecked")
    default  <R> Option<R> flatten() {
        if (isNone()) return Option.none();
        T t = unwrap();
        if (t instanceof Option<?> unknown) {
            Option<R> opt = (Option<R>) unknown;
            return opt.flatten();
        }
        return Option.some((R) t);
    }

    default Optional<T> asOptional() {
        if (isNone()) return Optional.empty();
        return Optional.ofNullable(unwrapUnchecked());
    }

    @SuppressWarnings("unchecked")
    default T unwrapOrDefault(T... ignore) {
        if (isSome()) return unwrapUnchecked();

        Class<T> clazz = (Class<T>) ignore.getClass().getComponentType();
        if (clazz == byte.class || clazz == Byte.class) return (T) (Byte) (byte) 0;
        if (clazz == short.class || clazz == Short.class) return (T) (Short) (short) 0;
        if (clazz == int.class || clazz == Integer.class) return (T) (Integer) 0;
        if (clazz == long.class || clazz == Long.class) return (T) (Long) 0L;
        if (clazz == float.class || clazz == Float.class) return (T) (Float) 0f;
        if (clazz == double.class || clazz == Double.class) return (T) (Double) 0d;
        if (clazz == char.class || clazz == Character.class) return (T) (Character) '\0';
        if (clazz == boolean.class || clazz == Boolean.class) return (T) (Boolean) false;
        if (clazz == List.class) return (T) Collections.EMPTY_LIST;
        if (clazz == String.class) return (T) "";
        return null;
    }

    @SuppressWarnings("unchecked")
    default T unwrapOrIdentity(T... ignore) {
        if (isSome()) return unwrapUnchecked();

        Class<T> clazz = (Class<T>) ignore.getClass().getComponentType();
        if (Utils.TsContain(clazz, Color.class, RgbColor.class)) return (T) RgbColor.WHITE;
        if (clazz == byte.class || clazz == Byte.class) return (T) (Byte) (byte) 1;
        if (clazz == short.class || clazz == Short.class) return (T) (Short) (short) 1;
        if (clazz == int.class || clazz == Integer.class) return (T) (Integer) 1;
        if (clazz == long.class || clazz == Long.class) return (T) (Long) 1L;
        if (clazz == float.class || clazz == Float.class) return (T) (Float) 1f;
        if (clazz == double.class || clazz == Double.class) return (T) (Double) 1d;
        if (clazz == boolean.class || clazz == Boolean.class) return (T) (Boolean) true;
        return null;
    }

    default T unwrapOrNull() {
        if (isSome()) return unwrapUnchecked();
        return null;
    }

    default Option<T> or(Option<T> fallback) {
        if (isNone()) {
            return fallback;
        }
        return this;
    }

    default Option<T> orElse(Supplier<Option<T>> fallback) {
        if (isNone()) {
            return fallback.get();
        }
        return this;
    }
}
