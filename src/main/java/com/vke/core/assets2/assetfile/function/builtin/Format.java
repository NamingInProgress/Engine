package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.block.Block;
import com.vke.core.assets2.assetfile.block.BlockStmt;
import com.vke.core.assets2.assetfile.block.Value;
import com.vke.core.assets2.assetfile.function.AssetFunction;
import com.vke.core.assets2.assetfile.function.TypedValue;
import com.vke.core.assets2.assetfile.function.types.BLockType;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.utils.Utils;
import com.vke.utils.iter.Iter;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class Format implements AssetFunction {
    @Override
    public Signature getSignature() {
        return new Signature("format", Utils.arr(BLockType.I), StringType.I);
    }

    @Override
    public TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException {
        BLockType.Value blockValue = (BLockType.Value) arguments[0];
        Block block = blockValue.block();
        Value textVal = block.expectValue("text");
        SourceCursor.State textCursorState = textVal.getCursorState();
        StringType.Value textValue = StringType.I.convertFromValue(textVal, ctx, context);
        String formatString = textValue.value();
        Iter<BlockStmt.NamedValue> formattedVars = block.iterValues().filter(nv -> !nv.name().equals("text"));
        Map<String, String> vals = new HashMap<>();
        for (BlockStmt.NamedValue formattedVar : formattedVars) {
            StringType.Value formattedVal = StringType.I.convertFromValue(formattedVar.value(), ctx, context);
            vals.put(formattedVar.name(), formattedVal.value());
        }

        List<FmtPart> parts = parseFormat(formatString, textCursorState);
        StringBuilder builder = new StringBuilder();
        for (FmtPart part : parts) {
            builder.append(part.fmt(vals));
        }

        return new StringType.Value(cursorState, builder.toString());
    }

    private static List<FmtPart> parseFormat(String formatString, SourceCursor.State state) throws IOException {
        SourceCursor cur = new SourceCursor(formatString.toCharArray(), 0, "<format>");
        List<FmtPart> parts = new ArrayList<>();
        StringBuilder text = new StringBuilder();

        while (cur.peekChar() != '\0') {
            char c = cur.nextChar();
            if (c == '$') {
                if (cur.peekChar() == '$') {
                    cur.consume(1);
                    text.append('$');
                    continue;
                }

                if (!text.isEmpty()) {
                    parts.add(new FmtPart.StringFmtPart(state, text.toString()));
                    text.setLength(0);
                }

                SourceCursor.State varStart = cur.copyState();
                StringBuilder varName = new StringBuilder();
                boolean closed = false;

                while (cur.peekChar() != '\0') {
                    char next = cur.nextChar();
                    if (next == '$') {
                        if (cur.peekChar() == '$') {
                            cur.consume(1);
                            varName.append('$');
                            continue;
                        }
                        closed = true;
                        break;
                    }
                    varName.append(next);
                }

                if (!closed) {
                    throw new IOException(varStart.createExceptionMessage("Unclosed '$' in format string!"));
                }
                if (varName.isEmpty()) {
                    throw new IOException(varStart.createExceptionMessage("Empty variable name in format string!"));
                }

                parts.add(new FmtPart.VarFmtPart(varStart, varName.toString()));
            } else {
                text.append(c);
            }
        }

        if (!text.isEmpty()) {
            parts.add(new FmtPart.StringFmtPart(state, text.toString()));
        }

        return parts;
    }

    //beautiful 10/10 oop
    private static abstract class FmtPart {
        protected final SourceCursor.State cursorState;

        private FmtPart(SourceCursor.State cursorState) {
            this.cursorState = cursorState;
        }

        protected abstract String fmt(Map<String, String> vals) throws IOException;

        private static class StringFmtPart extends FmtPart {
            private final String content;

            private StringFmtPart(SourceCursor.State cursorState, String content) {
                super(cursorState);
                this.content = content;
            }

            @Override
            protected String fmt(Map<String, String> vals) {
                return content;
            }
        }

        private static class VarFmtPart extends FmtPart {
            private final String name;

            private VarFmtPart(SourceCursor.State cursorState, String name) {
                super(cursorState);
                this.name = name;
            }

            @Override
            protected String fmt(Map<String, String> vals) throws IOException {
                String res = vals.get(name);
                if (res == null) {
                    String error = cursorState.createExceptionMessage("Format val '" + name + "' not defined in the block!");
                    throw new IOException(error);
                }
                return res;
            }
        }
    }
}
