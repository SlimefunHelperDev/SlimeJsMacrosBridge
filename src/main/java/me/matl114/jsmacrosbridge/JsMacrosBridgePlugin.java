package me.matl114.jsmacrosbridge;

import me.matl114.hacks.api.ModuleGroup;
import me.matl114.jsApi.SlimefunHelperApi;
import me.matl114.managers.Tasks;
import me.matl114.utils.Debug;
import me.matl114.managers.config.Config;
import me.matl114.managers.config.ConfigLoader;
import me.matl114.plugins.SlimefunHelperPlugin;
import me.matl114.versioned.ModVersion;
import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

public final class JsMacrosBridgePlugin implements SlimefunHelperPlugin {
    private static final String ID = "slime_jsmacros_bridge";
    private JsMacrosModule module;

    public static boolean shouldAutoImportSymbols() {
        JsMacrosBridgePlugin plugin = INSTANCE;
        return plugin != null && plugin.module != null
                && plugin.module.enable.get() && plugin.module.autoImportSymbols.get();
    }

    private static JsMacrosBridgePlugin INSTANCE;

    @Override
    public void onConfigBootstrap() {
    }

    @Override
    public void onListenerBootstrap() {}

    @Override
    public void onModuleBootstrap() {
        INSTANCE = this;
        if (!FabricLoader.getInstance().isModLoaded("jsmacros")
                && !FabricLoader.getInstance().isModLoaded("jsmacrosce")) {
            return;
        }
        ModuleGroup group = new ModuleGroup("Tasks");
        group.registerFactories(manager -> module = new JsMacrosModule().register(manager));
        registerModuleGroup(group);
    }

    @Override
    public void postInitialize() {
        if ((FabricLoader.getInstance().isModLoaded("jsmacros")
                        || FabricLoader.getInstance().isModLoaded("jsmacrosce"))
                && module != null && module.enable.get()) {
            SlimefunHelperApi.init();
            Tasks.scheduleDelayed(() -> {
                try {
                    JsMacrosRuntime.registerEvent();
                } catch (ReflectiveOperationException error) {
                    Debug.info(error);
                }
            }, 2);
        }
    }

    @Override
    public ModVersion getMinimumVersion() {
        return ModVersion.parse("1.2.1.1");
    }

    @Override
    public String getPluginId() {
        return ID;
    }

    @Override
    public ModContainer getContainer() {
        return FabricLoader.getInstance().getModContainer(ID).orElseThrow();
    }
}
