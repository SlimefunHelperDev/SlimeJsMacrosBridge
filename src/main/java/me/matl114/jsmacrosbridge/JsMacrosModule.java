package me.matl114.jsmacrosbridge;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import it.unimi.dsi.fastutil.ints.IntArrayList;
import it.unimi.dsi.fastutil.ints.IntList;
import me.matl114.events.Event;
import me.matl114.events.Listener;
import me.matl114.hacks.utils.config.NBTTypes;
import me.matl114.hacks.utils.config.PrimitivePairList;
import me.matl114.managers.Configs;
import me.matl114.managers.Tasks;
import me.matl114.managers.config.NBTRef;
import me.matl114.utils.Debug;
import me.matl114.utils.commands.commandGroup.AbstractMainCommand;
import me.matl114.utils.commands.commandGroup.CommandContext;
import me.matl114.utils.commands.commandGroup.SubCommand;
import me.matl114.utils.commands.commandGroup.TreeSubCommand;
import me.matl114.utils.commands.params.SimpleCommandArgs;
import me.matl114.hacks.api.BaseModule;
import me.matl114.hacks.api.ModulePath;
import me.matl114.managers.config.FlagRef;
import me.matl114.managers.input.IHotKey;
import me.matl114.managers.input.IInputManager;
import me.matl114.managers.input.KeyCode;
import me.matl114.managers.input.MultiKeyBind;
import me.matl114.managers.input.SimpleInputManager;
import net.minecraft.text.Text;

public final class JsMacrosModule extends BaseModule implements IHotKey {
    private final ModulePath path = makePath(Configs.MISC_CONFIG, "jsmacros");
    public final FlagRef enable = builder(path.add("enable"), Boolean.class).defaultValue(true).build();
    public final FlagRef autoImportSymbols = builder(path.add("auto-import-symbols"), Boolean.class).defaultValue(false).build();
    public final FlagRef keyEventsToEvent = builder(path.add("key-events-to-event"), Boolean.class).defaultValue(false).build();
    public final NBTRef<PrimitivePairList<MultiKeyBind, String>> hotkeys = builder(
                    path.add("hotkeys"), PrimitivePairList.<MultiKeyBind, String>parameter())
            .defaultValue(new PrimitivePairList<>(
                    "widget.jsmacros.hotkey",
                    "widget.jsmacros.context",
                    NBTTypes.KEY_BIND_TYPE,
                    NBTTypes.STRING_TYPE,
                    Optional.empty(),
                    Optional.of(""),
                    List.of()))
            .build();
    private static final IntList ALL_KEYCODES = new IntArrayList(KeyCode.getKeyMap().values());

    public JsMacrosModule() {
        super("JsMacros");
        bindFlag(enable);
    }

    @Override
    public void registerAll() {
        super.registerAll();
        registerAsSubCommand("jsmacros", JsMacrosCommand::new);
        SimpleInputManager.getInstance().registerHotKeys(this);
    }

    @Override
    public void unregisterAll() {
        super.unregisterAll();
        SimpleInputManager.getInstance().unregisterHotKeys(this);
    }

    @Override
    public boolean handleKeyInput(IInputManager manager, int keyCode, boolean isStateChanged, boolean isClicked) {
        if (!enable.get() || !keyEventsToEvent.get() || !isStateChanged || !isClicked || checkNull()) return false;
        boolean handled = false;
        for (var entry : hotkeys.get().list()) {
            MultiKeyBind bind = entry.getFirst();
            if (bind.isEmpty() || keyCode != bind.getLastKey() || !bind.isAllPressed()) continue;
            Event<IHotKey> event = new Event<>(this, true, false, manager);
            Listener.getHotKeyTriggeredListener().handleValue(event);
            if (event.isCancelled()) continue;
            dispatchHotkey(entry.getSecond());
            if (bind.isToggleOnRelease()) {
                Tasks.scheduleRepeatedPre(() -> {
                    if (!bind.isAllPressed()) {
                        if (enable.get() && keyEventsToEvent.get() && !checkNull()) {
                            dispatchHotkey(entry.getSecond());
                        }
                        return true;
                    }
                    return false;
                }, 1, 1);
            }
            handled |= !bind.isAllowVanilla();
        }
        return handled;
    }

    private void dispatchHotkey(String context) {
        try {
            JsMacrosRuntime.triggerEvent("hotkey", context);
        } catch (ReflectiveOperationException error) {
            Debug.info(error);
        }
    }

    @Override
    public String getIdentifier() {
        return "slime-jsmacros-bridge.key-events";
    }

    @Override
    public IntList getRelatedKeyCode() {
        return ALL_KEYCODES;
    }

    @Override
    public void addRegisteredManager(IInputManager manager) {}

    private final class JsMacrosCommand extends AbstractMainCommand {
        private final TreeSubCommand main = mainBuilder().name("").build();

        private JsMacrosCommand() {
            main.subBuilder(SubCommand.taskBuilder())
                    .name("list")
                    .post(command -> command.executor(CommandContext.run(JsMacrosModule.this::listScripts)))
                    .complete()
                    .subBuilder(SubCommand.taskBuilder())
                    .name("exec")
                    .arg(SimpleCommandArgs.argumentBuilder().name("script").build())
                    .post(command -> command.executor(CommandContext.run(
                            args -> JsMacrosModule.this.execScript(args.nextNonnullString()))))
                    .complete();
        }
    }

    private Path scriptDirectory() {
        if (!enable.get()) {
            Debug.chat(Text.literal("JsMacros bridge is not available"));
            return null;
        }
        try {
            return JsMacrosRuntime.scriptDirectory().toAbsolutePath().normalize();
        } catch (ReflectiveOperationException error) {
            Debug.chat(Text.literal("JsMacros bridge is not available: " + error.getMessage()));
            return null;
        }
    }

    private void listScripts() {
        Path root = scriptDirectory();
        if (root == null) return;
        try (var files = Files.walk(root)) {
            var scripts = files.filter(Files::isRegularFile)
                    .filter(path -> path.getFileName().toString().endsWith(".js"))
                    .map(root::relativize)
                    .map(Path::toString)
                    .sorted(Comparator.naturalOrder())
                    .toList();
            Debug.chat(Text.literal(scripts.isEmpty() ? "No JsMacros scripts found" : String.join(", ", scripts)));
        } catch (IOException error) {
            Debug.chat(Text.literal("Failed to list JsMacros scripts: " + error.getMessage()));
        }
    }

    private void execScript(String name) {
        Path root = scriptDirectory();
        if (root == null) return;
        Path script = root.resolve(name).normalize();
        if (!script.startsWith(root) || !Files.isRegularFile(script) || !script.getFileName().toString().endsWith(".js")) {
            Debug.chat(Text.literal("JsMacros script not found: " + name));
            return;
        }
        try {
            JsMacrosRuntime.runScript(root.relativize(script).toString());
        } catch (ReflectiveOperationException error) {
            Debug.chat(Text.literal("Failed to start JsMacros script: " + error.getMessage()));
            return;
        }
        Debug.chat(Text.literal("Started JsMacros script: " + root.relativize(script)));
    }
}
