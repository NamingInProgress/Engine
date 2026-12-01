package com.vke.core.assets2.assetfile.function;

import org.jetbrains.annotations.NotNull;

import java.util.Objects;

public interface AssetFunction {
    Signature getSignature();
    TypedValue invoke(TypedValue[] arguments);

    record Signature(String name, ValueType[] argTypes, ValueType returnType) {
        @Override
        public boolean equals(Object obj) {
            if (obj instanceof Signature(String oName, ValueType[] oArgTypes, ValueType oReturnType)) {
                if(!Objects.equals(name, oName) || !returnType.nameEq(oReturnType)) {
                    return false;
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
            builder.append(returnType.getName());
            return builder.toString();
        }
    }
}
