package com.vke.core.assets2.assetfile.token;

import com.vke.api.parsing.Token;

public class AssetfileT implements Token<AssetfileTT> {
    private final AssetfileTT tt;
    private final String content;
    public boolean spaceBefore;

    public AssetfileT(AssetfileTT tt) {
        this(tt, null);
    }

    public AssetfileT(AssetfileTT tt, String content) {
        this.tt = tt;
        this.content = content;
    }

    public String getContent() {
        return content;
    }

    @Override
    public AssetfileTT getTokenType() {
        return tt;
    }

    @Override
    public String toString() {
        return tt.repr();
    }
}
