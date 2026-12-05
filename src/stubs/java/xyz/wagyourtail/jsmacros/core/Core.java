package xyz.wagyourtail.jsmacros.core;

import xyz.wagyourtail.jsmacros.core.library.LibraryRegistry;
import xyz.wagyourtail.jsmacros.core.config.ConfigManager;
import xyz.wagyourtail.jsmacros.core.config.ScriptTrigger;
import xyz.wagyourtail.jsmacros.core.event.BaseEvent;
import xyz.wagyourtail.jsmacros.core.language.EventContainer;
import xyz.wagyourtail.jsmacros.core.event.BaseEventRegistry;

public class Core {
    public LibraryRegistry libraryRegistry;
    public ConfigManager config;
    public BaseEventRegistry eventRegistry;
    public EventContainer<?> exec(ScriptTrigger trigger, BaseEvent event) { return null; }
}
