package com.vke.core.assets2;

import com.vke.core.Identifier;
import com.vke.core.assets2.assetfile.block.Block;
import com.vke.core.assets2.assetfile.stage.ChainedTransformer;
import com.vke.utils.io.SegmentedPath;

import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public final class AssetCandCtx {
    private final Path root;
    private Path ctxNode;
    private final Map<String, Path> bindings;
    private Path candidate;
    private SegmentedPath segmentedCandidate;
    private Block args;
    private final ChainedTransformer chainedTransformer;
    private Identifier assetName;
    private Block postProcess;

    public AssetCandCtx(Path root, Path ctxNode) {
        this.root = root;
        this.ctxNode = ctxNode;
        this.bindings = new HashMap<>();
        this.chainedTransformer = new ChainedTransformer();
    }

    public Path root() {
        return root;
    }

    public Path ctxNode() {
        return ctxNode;
    }

    public void setCtxNode(Path ctxNode) {
        this.ctxNode = ctxNode;
    }

    public void setCandidate(Path candidate) {
        this.candidate = candidate;
        this.segmentedCandidate = SegmentedPath.ofPath(candidate);
    }

    public Path getCandidate() {
        return candidate;
    }

    public SegmentedPath getSegmentedCandidate() {
        return segmentedCandidate;
    }

    public Map<String, Path> bindings() {
        return bindings;
    }

    public AssetCandCtx copy() {
        AssetCandCtx ctx = new AssetCandCtx(root, ctxNode);
        ctx.bindings().putAll(bindings);
        ctx.setCandidate(candidate);
        ctx.args = args;
        ctx.assetName = assetName;
        return ctx;
    }

    public void setArgs(Block args) {
        this.args = args;
    }

    public Block getArgs() {
        return args;
    }

    public Identifier getAssetName() {
        return assetName;
    }

    public void setAssetName(Identifier assetName) {
        this.assetName = assetName;
    }

    public void withPrevious(AssetCandCtx previous) {
        bindings.putAll(previous.bindings);
        setCtxNode(previous.ctxNode);
    }

    public ChainedTransformer getChainedTransformer() {
        return chainedTransformer;
    }

    public void setPostProcessBlock(Block ppBlock) {
        this.postProcess = ppBlock;
    }

    public Block getPostProcessBlock() {
        return postProcess;
    }
}
