package com.vke.api.parsing;

import com.vke.utils.Utils;
import com.vke.utils.iter.Iter;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.function.Function;

public abstract class AbstractTokenizer<T extends Token<TT>, TT extends TokenType> {
    protected final SourceCursor cursor;
    private final ArrayDeque<T> buffer;

    protected AbstractTokenizer(SourceCursor cursor) {
        this.cursor = cursor;
        buffer = new ArrayDeque<>();
    }

    protected abstract T tokenize() throws IOException;

    public T next() throws IOException {
        if (!buffer.isEmpty()) {
            return buffer.removeFirst();
        }

        return tokenize();
    }

    public T expectNext() throws IOException {
        T next = next();
        if (next == null) {
            cursor.error_EndOfFile();
        }
        return next;
    }

    public T expectAnyOf(TT... types) throws IOException {
        T next = expectNext();
        TT type = next.getTokenType();
        if (!Utils.TsContain(type, types)) {
            StringBuilder errorMsg = new StringBuilder("Unexpected '")
                    .append(next);
            if (types.length == 1) {
                errorMsg
                        .append("', allowed is only '")
                        .append(types[0].repr())
                        .append('\'');

                cursor.error(errorMsg.toString());
            } else {
                errorMsg.append("', allowed are ");
                errorMsg.append(joinNiceLanguage(types, TokenType::repr));
                errorMsg.append('.');
                cursor.error(errorMsg.toString());
            }
        }
        return next;
    }

    public void putback(T token) {
        this.buffer.addLast(token);
    }

    public T peek() throws IOException {
        if (!buffer.isEmpty()) {
            return buffer.getFirst();
        }
        T next = tokenize();
        buffer.addFirst(next);
        return next;
    }

    public boolean peek(TT tt) throws IOException {
        T next = peek();
        return next.getTokenType().equals(tt);
    }

    protected String collectNameNoDigitStart() throws IOException {
        return collectNameNoDigitStart("");
    }

    protected String collectNameNoDigitStart(String extraAllow) throws IOException {
        return collectNameNoDigitStart(extraAllow, "");
    }

    protected String collectNameNoDigitStart(String extraAllow, String ban) throws IOException {
        return collectNameNoDigitStart(extraAllow, ban, ban + '\0');
    }

    protected String collectNameNoDigitStart(String extraAllow, String ban, String stop) throws IOException {
        char next = cursor.peekChar();
        if (next == '\0') {
            if (sc(stop, next)) {
                return "";
            }
            cursor.error_EndOfFile();
        }
        if (Character.isDigit(next)) {
            cursor.error_UnexpectedChar("any non-digit chars");
        }
        cursor.nextChar();
        StringBuilder ret = new StringBuilder().append(next);
        next = cursor.peekChar();
        while (!sc(stop, next)) {
            if (next == '\0') {
                cursor.error_EndOfFile();
            }
            cursor.nextChar();
            if (sc(ban, next)) {
                cursor.error_UnexpectedChar("this character is explicitly banned, allowed is " + getAllowedMsgName(extraAllow));
            }
            if (Character.isLetterOrDigit(next) || sc(extraAllow, next)) {
                ret.append(next);
            } else {
                cursor.error_UnexpectedChar("allowed is " + getAllowedMsgName(extraAllow));
            }
        }
        return ret.toString();
    }

    private static String getAllowedMsgName(String allow) {
        if (allow.isEmpty()) {
            return "any letter or digit";
        } else {
            Character[] chars = charObjs(allow);
            return "any letter, digit or one of " + joinNiceLanguage(chars);
        }
    }

    private static boolean sc(String s, char c) {
        for (char ch : s.toCharArray()) {
            if (ch == c) return true;
        }
        return false;
    }

    private static boolean scIgnoreCase(String s, char c) {
        char lower = Character.toLowerCase(c);
        for (char ch : s.toCharArray()) {
            if (Character.toLowerCase(ch) == lower) return true;
        }
        return false;
    }

    private static <T> String joinNiceLanguage(T[] objects) {
        return joinNiceLanguage(objects, Object::toString);
    }

    private static <T> String joinNiceLanguage(T[] objects, Function<T, String> toRepr) {
        if (objects.length == 0) return "";
        StringBuilder builder = new StringBuilder()
                .append('\'')
                .append(toRepr.apply(objects[0]))
                .append('\'');

        for (int i = 1; i < objects.length; i++) {
            if (i == objects.length - 1) {
                builder.append(" or ");
            } else {
                builder.append(", ");
            }
            builder.append('\'')
                    .append(toRepr.apply(objects[i]))
                    .append('\'');
        }
        return builder.toString();
    }

    private static Character[] charObjs(String s) {
        return Iter.of(s.chars().boxed())
                .<Character>cast()
                .toArray();
    }

    protected String collectDigits() throws IOException {
        StringBuilder result = new StringBuilder();
        while (Character.isDigit(cursor.peekChar())) {
            result.append(cursor.nextChar());
        }
        if (result.isEmpty()) cursor.error_UnexpectedChar("expected a digit");
        return result.toString();
    }

    protected String collect(String allow) throws IOException {
        StringBuilder result = new StringBuilder();
        while (sc(allow, cursor.peekChar())) {
            result.append(cursor.nextChar());
        }
        if (result.isEmpty()) {
            Character[] chars = charObjs(allow);
            cursor.error_UnexpectedChar("expected " + joinNiceLanguage(chars));
        }
        return result.toString();
    }

    protected String collectIgnoreCase(String allow) throws IOException {
        StringBuilder result = new StringBuilder();
        while (scIgnoreCase(allow, cursor.peekChar())) {
            result.append(cursor.nextChar());
        }
        if (result.isEmpty()) {
            Character[] chars = charObjs(allow);
            cursor.error_UnexpectedChar("expected (in any casing) " + joinNiceLanguage(chars));
        }
        return result.toString();
    }
}
