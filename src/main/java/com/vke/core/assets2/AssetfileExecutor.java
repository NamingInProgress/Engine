package com.vke.core.assets2;

import com.vke.api.assets.AssetHandle;
import com.vke.api.assets.AssetMeta;
import com.vke.api.parsing.xml.XmlDocument;
import com.vke.api.parsing.xml.XmlParser;
import com.vke.api.parsing.xml.node.XmlNode;
import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;
import com.vke.core.assets2.assetfile.Assetfile;
import com.vke.core.assets2.assetfile.AssetfileParser;
import com.vke.core.assets2.assetfile.block.*;
import com.vke.core.assets2.assetfile.function.types.BLockType;
import com.vke.core.assets2.assetfile.function.types.StringType;
import com.vke.core.assets2.assetfile.matchexpr.MatchExpr;
import com.vke.core.assets2.assetfile.stage.*;
import com.vke.core.assets2.handle.TransformedAssetHandle;
import com.vke.core.assets2.meta.BasicAssetMeta;
import com.vke.core.assets2.meta.FullAssetMeta;
import com.vke.core.parsing.config.xml.VkeXmlParser;
import com.vke.core.parsing.config.utils.XmlUtils;
import com.vke.utils.StringUtils;
import com.vke.utils.io.FileUtils;
import com.vke.utils.iter.Iter;
import com.vke.utils.iter.helpers.option.Option;
import com.vke.utils.iter.helpers.option.Some;
import com.vke.utils.tuple.Pair;

import java.io.IOException;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.function.BiConsumer;

public class AssetfileExecutor {
    private final String namespace;
    private final AssetContext context;
    private final Assetfile assetfile;

    private BiConsumer<AssetHandle<?>, String> onAssetCreated;
    private ArrayList<AssetCandCtx> toMatch;

    public AssetfileExecutor(String namespace, AssetContext context) throws IOException {
        this.namespace = namespace;
        this.context = context;
        AssetfileParser parser = new AssetfileParser();
        FileIdentifier assetfileFid = Assets.getAssetsForNamespace(namespace).extend("Assetfile");
        parser.setSource(assetfileFid);
        this.assetfile = parser.parse(context);
    }

    public void executeInNamespace(BiConsumer<AssetHandle<?>, String> onAssetCreated) throws IOException {
        this.onAssetCreated = onAssetCreated;

        FileIdentifier anchor = Assets.getAssetsForNamespace(namespace);
        iterateFiles(anchor);
    }

    private void iterateFiles(FileIdentifier anchor) throws IOException {
        for (FileIdentifier bundle : anchor.walkDirectories(1)) {
            iterateBundle(bundle);
        }
    }

    private void iterateBundle(FileIdentifier bundle) throws IOException {
        Path bundlePath = bundle.toPath();
        FileIdentifier bundleXml = bundle.extend(Assets.BUNDLE_XML_FILE);
        Iter<FileIdentifier> files = bundle.walkFiles().exclude(bundleXml);
        this.toMatch = new ArrayList<>();
        for (FileIdentifier file : files) {
            String extension = FileUtils.getExtensionLower(file);
            if ("vka".equals(extension)) {
                continue;
            }
            Path filepath = file.toPath();
            Path pathInsideBundle = bundlePath.relativize(filepath);
            AssetCandCtx ctx = new AssetCandCtx(bundlePath, pathInsideBundle);
            Path candidate = ctx.ctxNode();
            ctx.setCandidate(candidate);
            Identifier assetName = new Identifier(namespace, FileUtils.toNormalPath(pathInsideBundle));
            ctx.setAssetName(assetName);
            toMatch.add(ctx);
        }
        String bundleName = FileUtils.getFilename(bundle);
        executeForFiles(bundleName);
    }

    private FileIdentifier recosntructFileIdent(AssetCandCtx ctx) {
        Path cand = ctx.getCandidate();
        String bundleName = FileUtils.getFilename(ctx.root());
        FileIdentifier anchor = Assets.getAssetsForNamespace(namespace);
        FileIdentifier withBundle = anchor.extend(bundleName);
        return withBundle.extendPath(cand);
    }

    private Iter<AssetCandCtx> matches() {
        //since ts is lazy iterator, the commit things will also be up to date on the first recursion
        return Iter.of(toMatch).filter(ctx -> {
            FileIdentifier ident = recosntructFileIdent(ctx);
            return !context.getCommits().isFileCommitted(ident);
        });
    }

    private void executeForFiles(String bundleName) throws IOException {
        for (AssetCandCtx match : matches()) {
            if (match.getAssetName().equals(Identifier.of("vke:shaders/deferred/light_pass.fsh"))) {
                System.out.println();
            }
            matchFile(match.copy(), bundleName);
        }
    }

    private void matchFile(AssetCandCtx ctx, String bundleName) throws IOException {
        for (MatchExprBlock matchBlock : assetfile.getMatchBlocks()) {
            ExecResult res = executeMatchBlock(matchBlock, ctx, bundleName);
            if (res == ExecResult.STOP) return;
        }
    }

    private ExecResult executeMatchBlock(MatchExprBlock block, AssetCandCtx ctx, String bundleName) throws IOException {
        MatchExpr expr = block.getMatchExpr();
        if (expr.matches(ctx, ctx.getSegmentedCandidate())) {
            if (block.hasBinding()) {
                String bindingName = block.getBinding();
                ctx.bindings().put(bindingName, ctx.getCandidate());
            }
            return executeBlock(block.getBlock(), ctx, bundleName);
        }
        return ExecResult.CONTINUE;
    }

    private ExecResult executeBlock(Block block, AssetCandCtx ctx, String bundleName) throws IOException {
        for (BlockStmt stmt : block.stmts()) {
            switch (stmt) {
                case BlockStmt.ApplyTemplate applyTemplate -> {
                    ExecResult res = executeTemplate(applyTemplate.name(), applyTemplate.arguments(), ctx, bundleName);
                    if (res == ExecResult.STOP) return res;
                }
                case BlockStmt.MatchForPath matchForPath -> {
                    MatchExprBlock matchBlock = matchForPath.matchExprBlock();
                    for (AssetCandCtx match : matches()) {
                        AssetCandCtx copy = match.copy();
                        copy.withPrevious(ctx);
                        //a commit in here belongs to the matched file, not to the outer one
                        executeMatchBlock(matchBlock, copy, bundleName);
                    }
                }
                case BlockStmt.NamedValue(String name, Value value) -> {
                    if ("commit".equals(name)) {
                        handleCommit(value, ctx, bundleName);
                        return ExecResult.STOP;
                    }
                    if ("match-asset".equals(name)) {
                        handleMatchAsset(ctx, bundleName, value);
                        return ExecResult.CONTINUE;
                    }
                    if ("execute".equals(name)) {
                        BLockType.Value blockVal = BLockType.I.convertFromValue(value, ctx, context);
                        ExecResult res = executeBlock(blockVal.block(), ctx, bundleName);
                        if (res == ExecResult.STOP) return res;
                        continue;
                    }

                    AssetStage stage = context.resolveStage(name);
                    if (stage == null) {
                        String error = value.getCursorState().createExceptionMessage("Stage '" + name + "' is not registered!");
                        throw new IOException(error);
                    }
                    //technically smth could be both ig
                    if (stage instanceof AssetMetaStage metaStage) {
                        metaStage.applyForCandidate(ctx, context, value);
                    }
                    if (stage instanceof AssetTransformingStage transformerStage) {
                        AssetTransformer transformer = transformerStage.produceTransformer(ctx, context, value);
                        ctx.getChainedTransformer().chainTransformer(transformer);
                    }
                    if (stage instanceof AssetExecutingStage execStage) {
                        Option<Block> nextBlock = execStage.computeExecutingBlock(ctx, context, value);
                        if (nextBlock.isSome()) {
                            ExecResult res = executeBlock(nextBlock.unwrap(), ctx, bundleName);
                            if (res == ExecResult.STOP) return res;
                        }
                    }
                }
            }
        }
        return ExecResult.CONTINUE;
    }

    private ExecResult executeTemplate(String name, Block args, AssetCandCtx ctx, String bundleName) throws IOException {
        Template template = assetfile.findTemplate(name);
        if (template == null) {
            String error = args.getCursorState().createExceptionMessage("Template '" + name + "' is not defined!");
            throw new IOException(error);
        }
        ctx.setArgs(args);
        return executeBlock(template.getBlock(), ctx, bundleName);
    }

    private void handleCommit(Value value, AssetCandCtx ctx, String bundleName) throws IOException {
        StringType.Value strValue = StringType.I.convertFromValue(value, ctx, context);
        String commitModeStr = strValue.value().toUpperCase();
        try {
            CommitMode commitMode = CommitMode.valueOf(commitModeStr);

            Block postProcess = ctx.getPostProcessBlock();
            if (postProcess != null) {
                ctx.setPostProcessBlock(null);
                executeBlock(postProcess, ctx, bundleName);
            }

            FileIdentifier file = recosntructFileIdent(ctx);
            Pair<AssetMeta, ExecResult> vkaRes = handleVka(ctx, file, bundleName);
            if (vkaRes.v2 == ExecResult.STOP) {
                return;
            }
            AssetMeta meta = vkaRes.v1;

            if (commitMode == CommitMode.ASSET) {
                Identifier assetName = ctx.getAssetName();
                context.getCommits().commitAsset(assetName);
                commitAsset(ctx, bundleName, meta);
            } else if (commitMode == CommitMode.FILE) {
                context.getCommits().commitFile(file);
                commitAsset(ctx, bundleName, meta);
            }
        } catch (IllegalArgumentException e) {
            String options = StringUtils.joinNiceLanguage(CommitMode.values(), true);
            String error = value.getCursorState().createExceptionMessage("Illegal commit mode: '" + commitModeStr + "', valid values are " + options);
            throw new IOException(error);
        }
    }

    private void commitAsset(AssetCandCtx ctx, String bundleName, AssetMeta meta) {
        Path cand = ctx.getCandidate();
        AssetTransformer transformer = ctx.getChainedTransformer();
        FileIdentifier fid = Assets.getAssetsForNamespace(namespace).extend(bundleName).extendPath(cand);
        AssetHandle<?> handle = new TransformedAssetHandle<>(meta, transformer, fid);
        onAssetCreated.accept(handle, bundleName);
    }

    private Pair<AssetMeta, ExecResult> handleVka(AssetCandCtx ctx, FileIdentifier file, String bundleName) throws IOException {
        FileIdentifier vkaFile = file.extendRaw(".vka");
        XmlNode configuration = null;
        if (vkaFile.existsFile()) {
            XmlParser parser = new VkeXmlParser();
            parser.setSource(vkaFile);
            XmlDocument doc = parser.parse(context);
            XmlNode root = doc.getRoot();

            XmlNode overrideName = root.find("override-name");
            if (overrideName != null) {
                boolean local = overrideName.getAttr("local").asBooleanOption().unwrapOr(true);
                String name = XmlUtils.expectContent(overrideName, overrideName.getContent(), "a name as text content").asString();
                if (!local) {
                    ctx.setAssetName(new Identifier(namespace, name));
                } else {
                    Identifier currentAssetName = ctx.getAssetName();
                    FileIdentifier fid = currentAssetName.upgrade();
                    String filename = FileUtils.getFilename(fid);
                    String fullPath = currentAssetName.getPath();
                    String withoutFilename = fullPath.substring(0, fullPath.length() - filename.length());
                    Identifier newAssetName = new Identifier(namespace, withoutFilename + name);
                    ctx.setAssetName(newAssetName);
                }
            }

            if (XmlUtils.optionalBoolField(root, "skip") instanceof Some(Boolean val) && val) {
                return new Pair<>(null, ExecResult.STOP);
            }

            configuration = root.find("configuration");
        }

        if (configuration == null) {
            return new Pair<>(new BasicAssetMeta(bundleName, ctx.getAssetName()), ExecResult.CONTINUE);
        } else {
            return new Pair<>(new FullAssetMeta(bundleName, ctx.getAssetName(), configuration), ExecResult.CONTINUE);
        }
    }

    private void handleMatchAsset(AssetCandCtx ctx, String bundleName, Value value) throws IOException {
        BLockType.Value val = BLockType.I.convertFromValue(value, ctx, context);
        Block block = val.block();
        Value ppValue = block.tryFindValue("post-processing");
        if (ppValue != null) {
            BLockType.Value ppVal = BLockType.I.convertFromValue(ppValue, ctx, context);
            Block ppBlock = ppVal.block();
            ctx.setPostProcessBlock(ppBlock);
            matchFile(ctx, bundleName);
        }
    }

    private enum CommitMode {
        ASSET,
        FILE,
        DISCARD
    }

    private enum ExecResult {
        STOP,
        CONTINUE
    }
}
