package xyz.wagyourtail.jsmacros.core.config;

import java.nio.file.Path;

public class ScriptTrigger {
    public enum TriggerType { EVENT }
    public ScriptTrigger(TriggerType type, String event, Path scriptFile, boolean enabled, boolean joined) {}
}
