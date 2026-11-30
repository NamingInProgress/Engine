package com.vke.core.assets2;

import com.vke.core.FileIdentifier;

import java.io.IOException;

public interface AssetProtocol<T> {
    String getName();
    T loadFromIdentifier(FileIdentifier identifier) throws IOException;
}
