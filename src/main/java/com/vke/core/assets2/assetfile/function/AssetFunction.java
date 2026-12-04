package com.vke.core.assets2.assetfile.function;

import com.vke.api.parsing.SourceCursor;
import com.vke.core.assets2.AssetCandCtx;
import com.vke.core.assets2.AssetContext;
import org.jetbrains.annotations.NotNull;

import java.io.IOException;
import java.util.Objects;

public interface AssetFunction {
    Signature getSignature();
    TypedValue invoke(AssetCandCtx ctx, AssetContext context, TypedValue[] arguments, SourceCursor.State cursorState) throws IOException;

    record Signature(String name, ValueType[] argTypes, ValueType returnType) {
        @Override
        public boolean equals(Object obj) {
            if (obj instanceof Signature(String oName, ValueType[] oArgTypes, ValueType oReturnType)) {
                if(!Objects.equals(name, oName)) {
                    return false;
                }
                if (returnType != null && oReturnType != null) {
                    if (!returnType.nameEq(oReturnType)) {
                        return false;
                    }
                }
                if (argTypes.length != oArgTypes.length) {
                    return false;
                }
                for (int i = 0; i < argTypes.length; i++) {
                    if (!argTypes[i].nameEq(oArgTypes[i])) {
                        return false;
                    }
                }
                return true;
            }
            return false;
        }

        @Override
        public @NotNull String toString() {
            StringBuilder builder = new StringBuilder(name);
            builder.append('(');
            for (int i = 0; i < argTypes.length; i++) {
                builder.append(argTypes[i].getName());
                if (i + 1 != argTypes.length) {
                    builder.append(", ");
                }
            }
            builder.append(") -> ");
            if (returnType != null) {
                builder.append(returnType.getName());
            } else {
                builder.append("?");
            }
            return builder.toString();
        }
    }
}
