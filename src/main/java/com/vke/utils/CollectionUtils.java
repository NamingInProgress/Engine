package com.vke.utils;

import com.vke.utils.iter.Iter;
import com.vke.utils.iter.helpers.option.Option;
import com.vke.utils.iter.helpers.option.Some;

import java.util.Collection;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.function.Function;

public class CollectionUtils {
    public static <K, V> Map<K, V> mapFromValues(Collection<V> items, Function<V, Option<K>> keyGen) {
        Map<K, V> map = new HashMap<>(items.size());
        for (V item : items) {
            if (keyGen.apply(item) instanceof Some(K val)) {
                map.put(val, item);
            }
        }
        return map;
    }

    public static <T, K> Iter<T> drainMapValues(Map<K, T> map) {
        Iterator<K> keys = map.keySet().iterator();
        return () -> {
            if (!keys.hasNext()) {
                return Option.none();
            }
            K nextKey = keys.next();
            return Option.some(map.remove(nextKey));
        };
    }
}
