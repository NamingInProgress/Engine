package com.vke.core.assets2.assetfile;

import com.vke.api.parsing.AbstractParser;
import com.vke.core.Context;
import com.vke.core.assets2.assetfile.block.*;
import com.vke.core.assets2.assetfile.matchexpr.BaseExpr;
import com.vke.core.assets2.assetfile.matchexpr.MatchExpr;
import com.vke.core.assets2.assetfile.matchexpr.UnionExpr;
import com.vke.core.assets2.assetfile.matchexpr.WithoutExpr;
import com.vke.core.assets2.assetfile.matchexpr.base.*;
import com.vke.core.assets2.assetfile.token.AssetfileT;
import com.vke.core.assets2.assetfile.token.AssetfileTT;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

public class AssetfileParser extends AbstractParser<Assetfile> {
    @Override
    public Assetfile parse(Context context) throws IOException {
        openCursor();
        Assetfile result = new Assetfile();
        AssetfileTokenizer tk = new AssetfileTokenizer(cursor);

        while (tk.peek() != null) {
            if (tk.peek(AssetfileTT.Colon)) {
                tk.consume();
                String templateName = tk.expectAnyOf(AssetfileTT.Chars).getContent();
                tk.expectAnyOf(AssetfileTT.Colon);
                Block block = parseBlock(tk, null);
                result.putTemplate(templateName, new Template(templateName, block));
            } else {
                int line = cursor.getLine();
                MatchExprBlock matchExprBlock = parseMatchExprBlock(tk, "<pathmatch expression on line " + line + ">");
                result.addMatchBlock(matchExprBlock);
            }
        }

        return result;
    }

    private Block parseBlock(AssetfileTokenizer tk, String contextName) throws IOException {
        Block block = new Block(cursor.copyState(), contextName);
        parseBlock0(tk, block);
        return block;
    }

    private void parseBlock0(AssetfileTokenizer tk, Block block) throws IOException {
        tk.expectAnyOf(AssetfileTT.LBrace);
        if (tk.peek(AssetfileTT.RBrace)) {
            tk.consume();
            return;
        }
        while (!tk.peek(AssetfileTT.RBrace)) {
            if (tk.peek(AssetfileTT.Colon)) {
                tk.consume();
                String templateName = tk.expectAnyOf(AssetfileTT.Chars).getContent();
                tk.expectAnyOf(AssetfileTT.Colon);
                //apply template
                Block arguments = parseBlock(tk, ":" + templateName + ":'s arguments");
                BlockStmt stmt = new BlockStmt.ApplyTemplate(templateName, arguments);
                block.addStmt(stmt);
            } else if (tk.peek(AssetfileTT.Chars)) {
                //named value
                String name = tk.next().getContent();
                Value value;
                if (tk.peek(AssetfileTT.Colon)) {
                    tk.consume();
                    value = parseValue(tk, name);
                } else {
                    value = parseBlock(tk, name);
                }
                BlockStmt stmt = new BlockStmt.NamedValue(name, value);
                block.addStmt(stmt);
            } else {
                int line = cursor.getLine();
                MatchExprBlock matchExprBlock = parseMatchExprBlock(tk, "<pathmatch expression on line " + line + ">");
                BlockStmt stmt = new BlockStmt.MatchForPath(matchExprBlock);
                block.addStmt(stmt);
            }

            if (!tk.peek(AssetfileTT.RBrace)) {
                tk.expectAnyOf(AssetfileTT.Comma);
            }
        }
        tk.expectAnyOf(AssetfileTT.RBrace);
    }

    private Value parseValue(AssetfileTokenizer tk, String contextName) throws IOException {
        if (tk.peek(AssetfileTT.QuotChars)) {
            String content = tk.next().getContent();
            return new StringValue(cursor.copyState(), content);
        } else if (tk.peek(AssetfileTT.Chars)) {
            String string = tk.next().getContent();
            if (tk.peek(AssetfileTT.LParen)) {
                List<Value> args = parseFnArgs(tk, string);
                return  new FnCallValue(cursor.copyState(), string, args);
            } else {
                return new StringValue(cursor.copyState(), string);
            }
        } else if (tk.peek(AssetfileTT.LBrace)) {
            return parseBlock(tk, contextName);
        } else {
            BaseExpr matchExpr = parseMatchExprBase(tk);
            return new PathExprValue(cursor.copyState(), matchExpr);
        }
    }

    private List<Value> parseFnArgs(AssetfileTokenizer tk, String fnName) throws IOException {
        tk.expectAnyOf(AssetfileTT.LParen);
        List<Value> args = new ArrayList<>();
        int i = 1;
        while (!tk.peek(AssetfileTT.RParen)) {
            String context = String.format("Argument %d of function %s", i, fnName);
            args.add(parseValue(tk, context));
            if (!tk.peek(AssetfileTT.RParen)) {
                tk.expectAnyOf(AssetfileTT.Comma);
            }
            i++;
        }
        tk.expectAnyOf(AssetfileTT.RParen);
        return args;
    }

    private MatchExprBlock parseMatchExprBlock(AssetfileTokenizer tk, String contextName) throws IOException {
        MatchExpr matchExpr = parseMatchExpr(tk);
        String binding = null;
        if (tk.peek(AssetfileTT.Chars)) {
            binding = tk.next().getContent();
        }
        Block block = parseBlock(tk, contextName);
        return new MatchExprBlock(matchExpr, binding, block);
    }

    private MatchExpr parseMatchExpr(AssetfileTokenizer tk) throws IOException {
        MatchExpr result = parseMatchExprBase(tk);
        //left associative: a \ b \ c means (a \ b) \ c
        while (tk.peek(AssetfileTT.Pipe, AssetfileTT.Backslash)) {
            AssetfileT operator = tk.next();
            MatchExpr other = parseMatchExprBase(tk);
            if (operator.getTokenType() == AssetfileTT.Pipe) {
                result = new UnionExpr(result, other);
            } else {
                result = new WithoutExpr(result, other);
            }
        }
        return result;
    }

    private BaseExpr parseMatchExprBase(AssetfileTokenizer tk) throws IOException {
        BasePart root = null;
        while (root == null || tk.peek(AssetfileTT.Slash)) {
            //if we are not the first segment, this has to be a connection slash
            if (root != null) {
                tk.consume();
            }
            if (root == null) {
                if (tk.peek(AssetfileTT.Slash)) {
                    tk.consume();
                    root = new RootPart();
                    continue;
                } else if (tk.peek(AssetfileTT.Tilde)) {
                    tk.consume();
                    if (tk.peek(AssetfileTT.Chars)) {
                        String binding = tk.next().getContent();
                        boolean isDirMode = false;
                        if (tk.peek(AssetfileTT.Slash)) {
                            tk.consume();
                            isDirMode = true;
                        }
                        root = new BindingPart(binding, cursor.copyState(), isDirMode);
                        continue;
                    }
                    boolean isDirMode = false;
                    if (tk.peek(AssetfileTT.Slash)) {
                        tk.consume();
                        isDirMode = true;
                    }
                    root = new CurrentPart(isDirMode);
                    continue;
                } else {
                    cursor.error("Illegal pathmatch expression start: must start with either a '/' (root), '~' (current) or '~NAME' (binding)");
                }
            }

            if (tk.matches(AssetfileTT.Plus, AssetfileTT.Plus)) {
                tk.consume(2);
                root = nextPart(root, new SkipAtLeastOneLevelsPart());
            } else if (tk.matches(AssetfileTT.Star, AssetfileTT.Star)) {
                tk.consume(2);
                root = nextPart(root, new SkipAnyLevelsPart());
            } else if (tk.peek(AssetfileTT.DotDot)) {
                tk.consume();
                root = nextPart(root, new ParentPart());
            } else {
                String[] globPattern = collectGlobPattern(tk);
                root = nextPart(root, new GlobPart(globPattern));
            }
        }
        return new BaseExpr(root, cursor.copyState());
    }

    private BasePart nextPart(BasePart root, BasePart part) {
        if (root == null) return part;
        root.setLast(part);
        return root;
    }

    private String[] collectGlobPattern(AssetfileTokenizer tk) throws IOException {
        List<String> parts = new ArrayList<>();
        boolean lastWasStar = true;
        boolean first = true;
        while (tk.peek(AssetfileTT.Chars, AssetfileTT.Star)) {
            //whitespace ends the segment, otherwise the binding name gets swallowed
            if (!first && tk.peek().spaceBefore) break;
            first = false;
            AssetfileT next = tk.next();
            if (next.getTokenType() == AssetfileTT.Star) {
                if (lastWasStar) parts.add("");
                lastWasStar = true;
            } else {
                parts.add(next.getContent());
                lastWasStar = false;
            }
        }
        if (lastWasStar) parts.add("");
        return parts.toArray(String[]::new);
    }
}
