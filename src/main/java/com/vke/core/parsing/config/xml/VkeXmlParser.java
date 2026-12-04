package com.vke.core.parsing.config.xml;

import com.vke.api.parsing.AbstractParser;
import com.vke.api.parsing.xml.DefaultXmlEntityResolver;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.XmlEntityResolver;
import com.vke.api.parsing.xml.XmlParser;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.Context;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.api.parsing.SourceCursor;
import com.vke.core.parsing.config.xml.node.XmlAbstractNode;
import com.vke.core.parsing.config.xml.node.XmlMetaNode;
import com.vke.core.parsing.config.xml.node.XmlStringContent;
import com.vke.core.parsing.config.xml.node.XmlTagNode;
import com.vke.core.parsing.config.xml.tokens.XmlT;
import com.vke.core.parsing.config.xml.tokens.XmlTT;
import com.vke.core.parsing.config.xml.tokens.XmlTokenizer;
import com.vke.utils.exception.Unreachable;
import com.vke.utils.iter.helpers.Option;

import java.io.IOException;
import java.io.InputStreamReader;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

public class VkeXmlParser extends AbstractParser<XmlDocument> implements XmlParser {
    private final List<XmlEntityResolver> entityResolvers;

    public VkeXmlParser() {
        this.entityResolvers = new ArrayList<>();
        entityResolvers.add(new DefaultXmlEntityResolver());
    }

    @Override
    public void addEntityResolver(XmlEntityResolver resolver) {
        this.entityResolvers.add(resolver);
    }

    @Override
    public XmlDocument parse(Context context) throws IOException {
        addEntityResolver(new NamespaceEntityResolver(context));
        openCursor();

        XmlTokenizer tokenizer = new XmlTokenizer(cursor);
        skipProlog(tokenizer);
        XmlNode root = parseNode(tokenizer, null);
        Identifier assetName = getFileName();
        entityResolvers.removeLast();
        return new VkeXmlDocument(assetName, root);
    }

    private void skipProlog(XmlTokenizer tokenizer) throws IOException {
        if (tokenizer.matches(XmlTT.LTri, XmlTT.QMark)) {
            var _ = parseNode(tokenizer, null);
            skipProlog(tokenizer);
        }
    }

    private XmlNode parseNode(XmlTokenizer tokenizer, XmlNode parent) throws IOException {
        tokenizer.expectAnyOf(XmlTT.LTri);
        if (tokenizer.peek(XmlTT.QMark)) {
            tokenizer.consume(1);
            Identifier name = parseName(tokenizer);
            XmlMetaNode node = new XmlMetaNode(name, parent);
            parseAttrs(tokenizer, node);
            tokenizer.expectAnyOf(XmlTT.QMark);
            tokenizer.expectAnyOf(XmlTT.RTri);
            return node;
        } else {
            Identifier name = parseName(tokenizer);
            XmlTagNode node = new XmlTagNode(name, parent, cursor.copyState());
            parseAttrs(tokenizer, node);
            if (tokenizer.peek(XmlTT.Slash)) {
                tokenizer.consume(1);
                tokenizer.expectAnyOf(XmlTT.RTri);
                return node;
            }
            tokenizer.expectAnyOf(XmlTT.RTri);
            parseTagContent(tokenizer, node);
            return node;
        }
    }

    private String parseChars(XmlTokenizer tokenizer, XmlTT tt) throws IOException {
        return parseChars(tokenizer, tt, tt != XmlTT.Chars);
    }

    private String parseChars(XmlTokenizer tokenizer, XmlTT tt, boolean allowEntities) throws IOException {
        StringBuilder builder = new StringBuilder();
        parseChars0(tokenizer, tt, allowEntities, builder);
        return builder.toString();
    }

    private String resolveEntity(String entity) throws IOException {
        for (XmlEntityResolver resolver : entityResolvers) {
            Option<String> maybe = resolver.tryResolve(entity);
            if (maybe.isSome()) return maybe.unwrap();
        }
        cursor.error("The entity &" + entity + "; could not be resolved, did you perchance forget to regiser a resolver for it?");
        throw new Unreachable();
    }

    private void parseChars0(XmlTokenizer tokenizer, XmlTT tt, boolean allowEntities, StringBuilder dst) throws IOException {
        while (true) {
            if (allowEntities && tokenizer.peek(XmlTT.Entity)) {
                String resolved = resolveEntity(tokenizer.next().getContent());
                dst.append(resolved);
            } else if (tokenizer.peek(tt)) {
                dst.append(tokenizer.next().getContent());
                if (!allowEntities) {
                    return;
                }
            } else {
                return;
            }
        }
    }

    private Identifier parseName(XmlTokenizer tokenizer) throws IOException {
        String first = parseChars(tokenizer, XmlTT.Chars);
        if (tokenizer.peek(XmlTT.Colon)) {
            tokenizer.consume(1);
            String second = parseChars(tokenizer, XmlTT.Chars);
            return new Identifier(first, second);
        }
        return new Identifier(XmlNode.DEFAULT_NAMESPACE, first);
    }

    private void parseAttrs(XmlTokenizer tokenizer, XmlAbstractNode target) throws IOException {
         while (tokenizer.peek(XmlTT.Chars)) {
             Identifier name = parseName(tokenizer);
             tokenizer.expectAnyOf(XmlTT.Eq);
             XmlT quot = tokenizer.expectAnyOf(XmlTT.QuotedChars);
             tokenizer.putback(quot);
             String content = parseChars(tokenizer, XmlTT.QuotedChars);
             target.addAttr(name, new XmlStringContent(content));
         }
    }

    private String formatName(Identifier name) {
        if (XmlNode.DEFAULT_NAMESPACE.equals(name.getNamespace())) {
            return name.getPath();
        }
        return name.toString();
    }

    private void parseTagContent(XmlTokenizer tokenizer, XmlTagNode tag) throws IOException {
        Identifier start = tag.getName();
        if (tokenizer.matches(XmlTT.LTri, XmlTT.Slash)) {
            tokenizer.consume(2);
            Identifier end = parseName(tokenizer);
            if (!Objects.equals(start, end)) {
                cursor.error(String.format("End-Tag </%s> does not equal Start-Tag <%s>", formatName(end), formatName(start)));
            }
            tokenizer.expectAnyOf(XmlTT.RTri);
            return;
        }

        if (tokenizer.peek(XmlTT.LTri)) {
            XmlNode child = parseNode(tokenizer, tag);
            tag.addChild(child);
            parseTagContent(tokenizer, tag);
            return;
        }

        String chars = parseChars(tokenizer, XmlTT.ContentChars);
        tag.setContent(new XmlStringContent(chars));
        parseTagContent(tokenizer, tag);
    }
}
