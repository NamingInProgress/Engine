package com.vke.utils;

import com.vke.utils.iter.Iter;
import org.lwjgl.PointerBuffer;
import org.lwjgl.system.MemoryStack;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Objects;
import java.util.function.Function;

public class StringUtils {
    public static <T> String joinNiceLanguage(T[] objects, boolean useAnd) {
        return joinNiceLanguage(objects, useAnd, Object::toString);
    }

    public static <T> String joinNiceLanguage(T[] objects, boolean useAnd, Function<T, String> toRepr) {
        if (objects.length == 0) return "";
        StringBuilder builder = new StringBuilder()
                .append('\'')
                .append(toRepr.apply(objects[0]))
                .append('\'');

        for (int i = 1; i < objects.length; i++) {
            if (i == objects.length - 1) {
                if (useAnd) {
                    builder.append(" and ");
                } else {
                    builder.append(" or ");
                }
            } else {
                builder.append(", ");
            }
            builder.append('\'')
                    .append(toRepr.apply(objects[i]))
                    .append('\'');
        }
        return builder.toString();
    }

    public static Character[] charObjs(String s) {
        return Iter.of(s.chars().boxed())
                .<Character>cast()
                .toArray();
    }

    public static boolean glob(String pattern, String query) {
        if (pattern == null || query == null) {
            return false;
        }
        return glob(pattern.split("\\*", -1), query);
    }

    public static boolean glob(String[] pattern, String query) {
        if (query == null || pattern == null) {
            return false;
        }
        if (pattern.length == 0) {
            return true;
        }

        if (pattern.length == 1) {
            return pattern[0].equals(query);
        }

        String prefix = pattern[0];
        String suffix = pattern[pattern.length - 1];

        if (query.length() < prefix.length() + suffix.length()) {
            return false;
        }

        if (!(query.startsWith(prefix) && query.endsWith(suffix))) {
            return false;
        }

        int start = prefix.length();
        int end = query.length() - suffix.length();
        int patLimit = pattern.length - 1;

        for (int i = 1; i < patLimit; i++) {
            String part = pattern[i];
            if (part.isEmpty()) {
                continue;
            }
            int partlen = part.length();

            int found = query.indexOf(part, start);
            if (found == -1 || found + partlen > end) {
                return false;
            }

            start = found + partlen;
        }

        return true;
    }

    public static List<String> unwrap(PointerBuffer buf) {
        int count = buf.remaining();

        List<String> l = new ArrayList<>();
        for (int i = 0; i < count; i++) {
            l.add(buf.getStringASCII(i));
        }

        return l;
    }

    public static PointerBuffer wrap(MemoryStack stack, Collection<String> strings) {
        PointerBuffer pb = stack.callocPointer(strings.size());
        for (String string : strings) {
            pb.put(stack.UTF8(string));
        }
        return pb.flip();
    }
}
