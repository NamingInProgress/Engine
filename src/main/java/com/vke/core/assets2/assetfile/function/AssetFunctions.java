package com.vke.core.assets2.assetfile.function;

import com.vke.utils.iter.helpers.option.Option;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AssetFunctions {
    private final Map<String, Overloads> overloads;

    public AssetFunctions() {
        this.overloads = new HashMap<>();
    }

    public void registerFunction(AssetFunction function) {
        Overloads o = overloads.computeIfAbsent(function.getSignature().name(), Overloads::new);
        o.registerFunction(function);
    }

    public Option<AssetFunction> findOptimalFunction(AssetFunction.Signature signature) {
        Overloads o = overloads.get(signature.name());
        if (o == null) {
            return Option.none();
        }
        return o.findOptimalFunction(signature.argTypes(), signature.returnType());
    }

    private static class Overloads {
        private final String name;
        private final List<AssetFunction> functions;
        private final Object functionsLock = new Object();

        private Overloads(String name) {
            this.name = name;
            this.functions = new ArrayList<>();
        }

        private void registerFunction(AssetFunction function) {
            synchronized (functionsLock) {
                AssetFunction.Signature sig = function.getSignature();
                for (AssetFunction registered : functions) {
                    if (registered.getSignature().equals(sig)) {
                        throw new IllegalArgumentException("Function " + sig + " is already registered! Please alter the parameter types, the return type or the name!");
                    }
                }

                functions.add(function);
            }
        }

        public Option<AssetFunction> findOptimalFunction(ValueType[] args, @Nullable ValueType returnType) {
            synchronized (functionsLock) {
                int bestScore = -1;
                int bestIndex = -1;

                for (int i = 0; i < functions.size(); i++) {
                    AssetFunction function = functions.get(i);
                    int score = scoreFunction(function.getSignature(), args, returnType);
                    if (score > bestScore) {
                        bestScore = score;
                        bestIndex = i;
                    }
                }

                if (bestIndex == -1) {
                    return Option.none();
                }
                return Option.some(functions.get(bestIndex));
            }
        }

        private int scoreFunction(AssetFunction.Signature cand, ValueType[] args, @Nullable ValueType ret) {
            ValueType[] candArgs = cand.argTypes();
            ValueType candRet = cand.returnType();

            if (candArgs.length != args.length) {
                return -1;
            }

            int score = 0;
            for (int i = 0; i < args.length; i++) {
                ValueType arg = args[i];
                ValueType candArg = candArgs[i];
                if (arg.nameEq(candArg)) {
                    score += 1000;
                } else if (candArg.canConvertFrom(arg)) {
                    score += 100;
                } else {
                    return -1;
                }
            }

            if (ret != null && candRet != null) {
                if (ret.nameEq(candRet)) {
                    score += 1000;
                } else if (candRet.canConvertTo(ret)) {
                    score += 100;
                } else {
                    return -1;
                }
            }

            return score;
        }
    }
}
