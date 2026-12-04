package com.vke.core.assets2.assetfile.function.builtin;

import com.vke.core.assets2.AssetContext;
import com.vke.core.assets2.assetfile.function.AssetFunctions;

public class __BuiltinFunctions {
    public static void register(AssetContext context) {
        AssetFunctions functions = context.getAssetFunctions();
        functions.registerFunction(new Format());
        functions.registerFunction(new Arg());
        functions.registerFunction(new Nameof());
        functions.registerFunction(new LogS_V());
        functions.registerFunction(new LogSS_V());
        functions.registerFunction(new Eq());
        functions.registerFunction(new Not());
        functions.registerFunction(new Decode());
        functions.registerFunction(new Nicknameof());
        functions.registerFunction(new FIlenameof());
        functions.registerFunction(new Lower());
        functions.registerFunction(new Upper());
    }
}
