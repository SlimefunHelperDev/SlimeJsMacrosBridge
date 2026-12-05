package me.matl114.jsmacrosbridge;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

final class JsMacrosRuntime {
    private static Object findCore(Class<?> coreClass, Class<?> clientClass) throws ReflectiveOperationException {
        for (Class<?> owner : new Class<?>[] {coreClass, clientClass}) {
            for (Field field : owner.getFields()) {
                if (Modifier.isStatic(field.getModifiers()) && field.getType() == coreClass) {
                    return field.get(null);
                }
            }
        }
        throw new NoSuchFieldException("JsMacros Core instance");
    }

    static Path scriptDirectory() throws ReflectiveOperationException {
        if (FabricLoader.getInstance().isModLoaded("jsmacrosce")) {
            return Ce.scriptDirectory();
        }
        if (FabricLoader.getInstance().isModLoaded("jsmacros")) {
            return Original.scriptDirectory();
        }
        throw new ClassNotFoundException("JsMacros");
    }

    static void runScript(String name) throws ReflectiveOperationException {
        if (FabricLoader.getInstance().isModLoaded("jsmacrosce")) {
            Ce.runScript(name);
        } else if (FabricLoader.getInstance().isModLoaded("jsmacros")) {
            Original.runScript(name);
        } else {
            throw new ClassNotFoundException("JsMacros");
        }
    }

    static void registerEvent() throws ReflectiveOperationException {
        if (FabricLoader.getInstance().isModLoaded("jsmacrosce")) {
            Ce.core().eventRegistry.addEvent(SlimeJsCEEvent.class);
        } else if (FabricLoader.getInstance().isModLoaded("jsmacros")) {
            Original.core().eventRegistry.addEvent(SlimeJsEvent.class);
        }
    }

    static void triggerEvent(String type, String context) throws ReflectiveOperationException {
        if (FabricLoader.getInstance().isModLoaded("jsmacrosce")) {
            var core = Ce.core();
            new SlimeJsCEEvent(core, type, context).trigger();
        } else if (FabricLoader.getInstance().isModLoaded("jsmacros")) {
            var core = Original.core();
            new SlimeJsEvent(core, type, context).trigger();
        }
    }

    private static final class Ce {
        private static com.jsmacrosce.jsmacros.core.Core core() throws ReflectiveOperationException {
            return (com.jsmacrosce.jsmacros.core.Core) findCore(
                    com.jsmacrosce.jsmacros.core.Core.class, com.jsmacrosce.jsmacros.client.JsMacrosClient.class);
        }

        static Path scriptDirectory() throws ReflectiveOperationException {
            return core().config.macroFolder.toPath();
        }

        static void runScript(String name) throws ReflectiveOperationException {
            core().exec(new com.jsmacrosce.jsmacros.core.config.ScriptTrigger(
                    com.jsmacrosce.jsmacros.core.config.ScriptTrigger.TriggerType.EVENT,
                    "", Path.of(name), true, false), null);
        }
    }

    private static final class Original {
        private static xyz.wagyourtail.jsmacros.core.Core core() throws ReflectiveOperationException {
            return (xyz.wagyourtail.jsmacros.core.Core) findCore(
                    xyz.wagyourtail.jsmacros.core.Core.class, xyz.wagyourtail.jsmacros.client.JsMacrosClient.class);
        }

        static Path scriptDirectory() throws ReflectiveOperationException {
            return core().config.macroFolder.toPath();
        }

        static void runScript(String name) throws ReflectiveOperationException {
            core().exec(new xyz.wagyourtail.jsmacros.core.config.ScriptTrigger(
                    xyz.wagyourtail.jsmacros.core.config.ScriptTrigger.TriggerType.EVENT,
                    "", Path.of(name), true, false), null);
        }
    }
}
