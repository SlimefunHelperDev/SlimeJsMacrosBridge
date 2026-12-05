package me.matl114.jsmacrosbridge;

import me.matl114.jsApi.Consts;
import me.matl114.jsApi.ReflectHelper;
import me.matl114.utils.Debug;

public final class AutoImportSymbols {
    public static void into(Object context) {
        if (!JsMacrosBridgePlugin.shouldAutoImportSymbols()) return;
        try {
            Object bindings = ReflectHelper.invoke(context, "getBindings", "js");
            Consts.importConstantNames(bindings);
        } catch (Throwable error) {
            Debug.info("Failed to auto-import JsMacros symbols");
            Debug.info(error);
        }
    }
}
