package me.matl114.jsmacrosbridge.mixin;

import me.matl114.jsmacrosbridge.AutoImportSymbols;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.jsmacrosce.jsmacros.core.language.BaseScriptContext", remap = false)
public abstract class JsMacrosCEContextMixin {
    @Inject(method = "setContext(Ljava/lang/Object;)V", at = @At("TAIL"), remap = false)
    private void slimeJsMacrosBridge$autoImport(Object context, CallbackInfo ci) {
        AutoImportSymbols.into(context);
    }
}
