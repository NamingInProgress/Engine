package com.vke.core.parsing.config.utils;

import com.vke.api.parsing.xml.node.XmlContent;
import com.vke.api.parsing.xml.node.XmlMissingContent;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Identifier;
import com.vke.utils.Infallible;
import com.vke.utils.StringUtils;
import com.vke.utils.Utils;
import com.vke.utils.exception.Unreachable;
import com.vke.utils.iter.helpers.option.None;
import com.vke.utils.iter.helpers.option.Option;
import com.vke.utils.iter.helpers.option.Some;
import org.jetbrains.annotations.Nullable;

import java.io.IOException;
import java.util.*;
import java.util.function.Function;

public class XmlUtils {
    public static XmlContent expectContent(XmlNode node, XmlContent content, String expected) throws IOException {
        String text = content.asStringOption().unwrapOrNull();
        if (text == null) {
            String error = String.format("Expected '%s' on <%s>", expected, node.getName());
            throwExceptionOnNode(node, error);
        }
        return content;
    }

    public static Infallible throwExceptionOnNode(XmlNode node, String message) throws IOException {
        String pos = node.describePositionInDoc();
        String error = String.format("%s:%n%s <<< HERE", message, pos);
        throw new IOException(error);
    }

    public static XmlNode merge(@Nullable XmlNode d1, @Nullable XmlNode d2) {
        if (d1 == null && d2 == null) return null;
        if (d1 == null) return d2;
        if (d2 == null) return d1;

        Identifier name = new Identifier(XmlNode.DEFAULT_NAMESPACE, "merge-" + d1.getName().getPath() + "-and-" + d2.getName().getPath());

        List<XmlNode> children = new ArrayList<>(d1.down().size() + d2.down().size());
        children.addAll(d1.down());
        children.addAll(d2.down());

        XmlContent content = XmlContent.MISSING;
        if (d1.getContent().has()) {
            String contentStr = d1.getContentText();
            if (d2.getContent().has()) {
                contentStr += d2.getContentText();
            }
            content = new SyntheticXmlContent(contentStr);
        }

        Map<Identifier, XmlContent> attrs = new HashMap<>();
        attrs.putAll(d1.getAttrs());
        attrs.putAll(d2.getAttrs());

        //this algorithm guarantees that a proper parent is chosen
        XmlNode parent = new Random().nextBoolean() ? d1 : d2;

        return new SyntheticXmlNode(name, content, attrs, parent, children);
    }

    public static XmlNode emptyNode() {
        return new SyntheticXmlNode(new Identifier(XmlNode.DEFAULT_NAMESPACE, ""), XmlContent.MISSING, Map.of(), null, List.of());
    }

    public static <T> Option<T> optionalAttr(XmlNode node, String name, Function<String, Option<T>> producer, Object[] items) throws IOException {
        Option<Option<T>> o = node.getAttr(name).map(producer);
        return switch (o) {
            case Some(Some(T val)) -> Option.some(val);
            case Some(None<?> _) -> {
                String pick = node.getAttrText(name);
                String options = StringUtils.joinNiceLanguage(items, true);
                String error = "Illegal attribute " + name + ". The options are " + options + ". Your pick " + pick + " is actually not a part of ts list.";
                throw new Unreachable(XmlUtils.throwExceptionOnNode(node, error));
            }
            case None() -> Option.none();
        };
    }

    public static <T> Option<T> optionalField(XmlNode node, String name, Function<String, Option<T>> producer, Object[] items) throws IOException {
        XmlNode field = node.find(name);
        if (field == null) return Option.none();
        Option<Option<T>> o = field.getContent().map(producer);
        return switch (o) {
            case Some(Some(T val)) -> Option.some(val);
            case Some(None<?> _) -> {
                String pick = field.getContentText();
                String options = StringUtils.joinNiceLanguage(items, true);
                String error = "Illegal field " + name + ". The options are " + options + ". Your pick " + pick + " is actually not a part of ts list.";
                throw new Unreachable(XmlUtils.throwExceptionOnNode(node, error));
            }
            case None() -> Option.none();
        };
    }

    public static Option<String> optionalStringField(XmlNode node, String name) throws IOException {
        return optionalField(node, name, Option::some, null);
    }

    public static Option<String> optionalStringAttr(XmlNode node, String name) throws IOException {
        return optionalAttr(node, name, Option::some, null);
    }

    public static Option<Boolean> optionalBoolField(XmlNode node, String name) throws IOException {
        return optionalField(node, name, s -> ("true".equals(s) ? Option.some(true) : ("false".equals(s) ? Option.some(false) : Option.none())), Utils.arr("true", "false"));
    }

    public static Option<Boolean> optionalBoolAttr(XmlNode node, String name) throws IOException {
        return optionalAttr(node, name, s -> ("true".equals(s) ? Option.some(true) : ("false".equals(s) ? Option.some(false) : Option.none())), Utils.arr("true", "false"));
    }

    private static final Object[] INTEGER_OPTIONS = Utils.arr("0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "-", "any combination of these");

    private static final Object[] FLOAT_OPTIONS = Utils.arr("digits", "-", ".", "e", "any valid floating-point number");

    public static Option<Integer> optionalIntField(XmlNode node, String name) throws IOException {
        return optionalField(node, name, s -> Option.useIfNotFaulty(() -> Integer.parseInt(s)), INTEGER_OPTIONS);
    }

    public static Option<Integer> optionalIntAttr(XmlNode node, String name) throws IOException {
        return optionalAttr(node, name, s -> Option.useIfNotFaulty(() -> Integer.parseInt(s)), INTEGER_OPTIONS);
    }

    public static Option<Float> optionalFloatField(XmlNode node, String name) throws IOException {
        return optionalField(node, name, s -> Option.useIfNotFaulty(() -> Float.parseFloat(s)), FLOAT_OPTIONS);
    }

    public static Option<Float> optionalFloatAttr(XmlNode node, String name) throws IOException {
        return optionalAttr(node, name, s -> Option.useIfNotFaulty(() -> Float.parseFloat(s)), FLOAT_OPTIONS);
    }

    public static Option<Double> optionalDoubleField(XmlNode node, String name) throws IOException {
        return optionalField(node, name, s -> Option.useIfNotFaulty(() -> Double.parseDouble(s)), FLOAT_OPTIONS);
    }

    public static Option<Double> optionalDoubleAttr(XmlNode node, String name) throws IOException {
        return optionalAttr(node, name, s -> Option.useIfNotFaulty(() -> Double.parseDouble(s)), FLOAT_OPTIONS);
    }

    public static Option<Long> optionalLongField(XmlNode node, String name) throws IOException {
        return optionalField(node, name, s -> Option.useIfNotFaulty(() -> Long.parseLong(s)), INTEGER_OPTIONS);
    }

    public static Option<Long> optionalLongAttr(XmlNode node, String name) throws IOException {
        return optionalAttr(node, name, s -> Option.useIfNotFaulty(() -> Long.parseLong(s)), INTEGER_OPTIONS);
    }

    public static Option<Short> optionalShortField(XmlNode node, String name) throws IOException {
        return optionalField(node, name, s -> Option.useIfNotFaulty(() -> Short.parseShort(s)), INTEGER_OPTIONS);
    }

    public static Option<Short> optionalShortAttr(XmlNode node, String name) throws IOException {
        return optionalAttr(node, name, s -> Option.useIfNotFaulty(() -> Short.parseShort(s)), INTEGER_OPTIONS);
    }

    public static Option<Byte> optionalByteField(XmlNode node, String name) throws IOException {
        return optionalField(node, name, s -> Option.useIfNotFaulty(() -> Byte.parseByte(s)), INTEGER_OPTIONS);
    }

    public static Option<Byte> optionalByteAttr(XmlNode node, String name) throws IOException {
        return optionalAttr(node, name, s -> Option.useIfNotFaulty(() -> Byte.parseByte(s)), INTEGER_OPTIONS);
    }
}