package com.vke.core.parsing;

import com.vke.api.parsing.SourceCursor;
import com.vke.utils.exception.Unreachable;

import java.io.IOException;

public class ParseUtils {
    public static char escape(SourceCursor cursor) throws IOException {
        char c = cursor.nextChar();
        if (c == '\\') {
            char escaped = cursor.nextChar();
            return switch (escaped) {
                case '\\' -> '\\';
                case 't'  -> '\t';
                case 'r'  -> '\r';
                case '0'  -> '\0';
                case 'n'  -> '\n';
                case 'b'  -> '\b';
                case 'f'  -> '\f';
                case '\'' -> '\'';
                case '"'  -> '"';
                case 'u'  -> {
                    int value =
                            (hexof(cursor.nextChar()) << 12) |
                                    (hexof(cursor.nextChar()) <<  8) |
                                    (hexof(cursor.nextChar()) <<  4) |
                                    hexof(cursor.nextChar());
                    yield (char) value;
                }
                default -> throw new Unreachable(cursor.error("Invalid escape sequence!"));
            };
        }
        return c;
    }

    public static int hexof(char c) {
        if (Character.isDigit(c)) {
            return c - '0';
        }
        char hex = Character.toUpperCase(c);
        return hex - 'A' + 10;
    }

    public static Object interpretString(String value) {
        if ("true".equals(value)) return true;
        if ("false".equals(value)) return false;

        try {
            return Float.parseFloat(value);
        } catch (NumberFormatException ignore) {
            return value;
        }
    }
}
