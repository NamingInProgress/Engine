package com.vke.api.parsing.xml.node;

import com.vke.utils.iter.helpers.option.Option;

import java.util.function.Function;

public interface XmlContent {
    XmlContent MISSING = new XmlMissingContent();

    String ERROR_WHEN_MISSING = "XmlContent must exist";

    default boolean has() {
        return asStringOption().isSome();
    }

    Option<String> asStringOption();

    default String asString() {
        return asStringOption().expect(ERROR_WHEN_MISSING);
    }

    default <T> Option<T> asGenericOption(Function<String, T> parser) {
        return asStringOption().map(parser);
    }

    default Option<Float> asFloatOption() { return asGenericOption(Float::parseFloat); }
    default Float asFloat() { return asFloatOption().expect(ERROR_WHEN_MISSING); }
    default Option<Double> asDoubleOption() { return asGenericOption(Double::parseDouble); }
    default Double asDouble() { return asDoubleOption().expect(ERROR_WHEN_MISSING); }
    default Option<Integer> asIntOption() { return asGenericOption(Integer::parseInt); }
    default Integer asInt() { return asIntOption().expect(ERROR_WHEN_MISSING); }
    default Option<Long> asLongOption() { return asGenericOption(Long::parseLong); }
    default Long asLong() { return asLongOption().expect(ERROR_WHEN_MISSING); }
    default Option<Boolean> asBooleanOption() { return asGenericOption(Boolean::parseBoolean); }
    default Boolean asBoolean() { return asBooleanOption().expect(ERROR_WHEN_MISSING); }

    default <T> Option<T> map(Function<String, T> mapper) {
        return asStringOption().map(mapper);
    }
}
