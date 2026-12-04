package com.vke.api.parsing;

import com.carrotsearch.hppc.predicates.CharPredicate;
import com.vke.utils.StringUtils;
import com.vke.utils.Utils;

import java.io.IOException;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;

public abstract class AbstractTokenizer<T extends Token<TT>, TT extends TokenType> {
    protected final SourceCursor cursor;
    private final ArrayDeque<T> buffer;

    protected AbstractTokenizer(SourceCursor cursor) {
        this.cursor = cursor;
        buffer = new ArrayDeque<>();
    }

    protected abstract T tokenize() throws IOException;

    public List<T> collectTokens() throws IOException {
        T next;
        List<T> list = new ArrayList<>();
        while ((next = next()) != null) {
            list.add(next);
        }
        return list;
    }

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
                errorMsg.append(StringUtils.joinNiceLanguage(types, false, TokenType::repr));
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
        if (next != null) buffer.addFirst(next);
        return next;
    }

    public boolean peek(TT tt) throws IOException {
        T next = peek();
        if (next == null) return false;
        return next.getTokenType().equals(tt);
    }

    @SafeVarargs
    public final boolean matches(TT... tts) throws IOException {
        List<T> peeked = new ArrayList<>();
        for (TT tt : tts) {
            T next = next();
            if (next == null || !next.getTokenType().equals(tt)) {
                if (next != null) {
                    buffer.addFirst(next);
                }
                for (int i = peeked.size() - 1; i >= 0; i--) {
                    T t = peeked.get(i);
                    buffer.addFirst(t);
                }
                return false;
            }
            peeked.add(next);
        }
        for (int i = peeked.size() - 1; i >= 0; i--) {
            T t = peeked.get(i);
            buffer.addFirst(t);
        }
        return true;
    }

    public void consume() throws IOException {
        consume(1);
    }

    public void consume(int len) throws IOException {
        for (int i = 0; i < len; i++) {
            next();
        }
    }

    protected String collectNameNoDigitStart() throws IOException {
        return collectNameNoDigitStart("", true);
    }

    protected String collectNameNoDigitStart(String extraAllow, boolean stopOnIllegal) throws IOException {
        return collectNameNoDigitStart(extraAllow, "", stopOnIllegal);
    }

    protected String collectNameNoDigitStart(String extraAllow, String ban, boolean stopOnIllegal) throws IOException {
        return collectNameNoDigitStart(extraAllow, ban, ban + '\0', stopOnIllegal);
    }

    protected String collectNameNoDigitStart(String extraAllow, String ban, String stop, boolean stopOnIllegal) throws IOException {
        char next = cursor.peekChar();
        if (next == '\0') {
            if (sc(stop, next)) {
                cursor.error("Empty names are not allowed!");
            }
            cursor.error_EndOfFile();
        }

        if (Character.isDigit(next)) {
            cursor.error_UnexpectedChar("any non-digit chars");
        }
        StringBuilder ret = new StringBuilder();
        next = cursor.peekChar();
        while (!sc(stop, next)) {
            if (next == '\0') {
                cursor.error_EndOfFile();
            }
            if (sc(ban, next)) {
                if (stopOnIllegal) {
                    break;
                }
                cursor.error_UnexpectedChar("this character is explicitly banned, allowed is " + getAllowedMsgName(extraAllow));
            }
            if (Character.isLetterOrDigit(next) || sc(extraAllow, next)) {
                ret.append(next);
            } else {
                if (stopOnIllegal) {
                    break;
                }
                cursor.error_UnexpectedChar("allowed is " + getAllowedMsgName(extraAllow));
            }
            cursor.nextChar();
            next = cursor.peekChar();
        }
        if (ret.isEmpty()) {
            cursor.error("Empty names are not allowed!");
        }
        return ret.toString();
    }

    private static String getAllowedMsgName(String allow) {
        if (allow.isEmpty()) {
            return "any letter or digit";
        } else {
            Character[] chars = StringUtils.charObjs(allow);
            return "any letter, digit or one of " + StringUtils.joinNiceLanguage(chars, false);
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
            Character[] chars = StringUtils.charObjs(allow);
            cursor.error_UnexpectedChar("expected " + StringUtils.joinNiceLanguage(chars, false));
        }
        return result.toString();
    }

    protected String collectIgnoreCase(String allow) throws IOException {
        StringBuilder result = new StringBuilder();
        while (scIgnoreCase(allow, cursor.peekChar())) {
            result.append(cursor.nextChar());
        }
        if (result.isEmpty()) {
            Character[] chars = StringUtils.charObjs(allow);
            cursor.error_UnexpectedChar("expected (in any casing) " + StringUtils.joinNiceLanguage(chars, false));
        }
        return result.toString();
    }

    protected String collectWhile(CharPredicate predicate) throws IOException {
        StringBuilder builder = new StringBuilder();
        char c;
        while ((c = cursor.peekChar()) != '\0' && predicate.apply(c)) {
            builder.append(cursor.nextChar());
        }
        return builder.toString();
    }

    public boolean peek(TT... allowed) throws IOException {
        T peeked = peek();
        if (peeked == null) return false;
        TT tt = peeked.getTokenType();
        return Utils.TsContain(tt, allowed);
    }
}
