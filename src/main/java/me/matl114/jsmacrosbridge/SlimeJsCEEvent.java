package me.matl114.jsmacrosbridge;

@com.jsmacrosce.jsmacros.core.event.Event("SlimeJsEvent")
public final class SlimeJsCEEvent extends com.jsmacrosce.jsmacros.core.event.BaseEvent {
    public final String type;
    public final String context;

    public SlimeJsCEEvent(com.jsmacrosce.jsmacros.core.Core core, String type, String context) {
        super(core);
        this.type = type;
        this.context = context;
    }
}
