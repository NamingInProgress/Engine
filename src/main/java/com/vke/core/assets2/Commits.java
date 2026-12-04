package com.vke.core.assets2;

import com.vke.core.FileIdentifier;
import com.vke.core.Identifier;

import java.util.HashSet;

public class Commits {
    private final HashSet<FileIdentifier> committedFiles = new HashSet<>();
    private final HashSet<Identifier> committedAssets = new HashSet<>();

    public boolean isFileCommitted(FileIdentifier ident) {
        return committedFiles.contains(ident);
    }

    public boolean isAssetCommitted(Identifier ident) {
        return committedAssets.contains(ident);
    }

    public void commitFile(FileIdentifier ident) {
        committedFiles.add(ident);
    }

    public void commitAsset(Identifier ident) {
        committedAssets.add(ident);
    }
}
