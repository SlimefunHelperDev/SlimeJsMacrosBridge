package me.matl114.jsmacrosbridge;

@xyz.wagyourtail.jsmacros.core.event.Event("SlimeJsEvent")
public final class SlimeJsEvent extends xyz.wagyourtail.jsmacros.core.event.BaseEvent {
    public final String type;
    public final String context;

    public SlimeJsEvent(xyz.wagyourtail.jsmacros.core.Core core, String type, String context) {
        super(core);
        this.type = type;
        this.context = context;
    }
}
