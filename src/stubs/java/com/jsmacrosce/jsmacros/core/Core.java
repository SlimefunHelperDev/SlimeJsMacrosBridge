package com.jsmacrosce.jsmacros.core;

import com.jsmacrosce.jsmacros.core.library.LibraryRegistry;
import com.jsmacrosce.jsmacros.core.config.ConfigManager;
import com.jsmacrosce.jsmacros.core.config.ScriptTrigger;
import com.jsmacrosce.jsmacros.core.event.BaseEvent;
import com.jsmacrosce.jsmacros.core.language.EventContainer;
import com.jsmacrosce.jsmacros.core.event.BaseEventRegistry;

public class Core {
    public LibraryRegistry libraryRegistry;
    public ConfigManager config;
    public BaseEventRegistry eventRegistry;
    public EventContainer<?> exec(ScriptTrigger trigger, BaseEvent event) { return null; }
}
