package VanillaExpansion;

import arc.Core;
import arc.Events;
import arc.struct.Seq;
import arc.util.Time;
import mindustry.game.EventType;

public class InitDialogSupport {
    public static boolean tap = false;
    public final static float delay = 10f;
    public static void init(){
        Events.on(EventType.TapEvent.class, r -> {
            if(tap) return;
            tap = true;
            Time.run(delay, () -> {
                tap = false;
            });
        });
    }
    public static boolean tap(){
        return tap;
    }
    public static boolean isFullWidth(char c) {
        return (c >= 0xFF01 && c <= 0xFF5E)
                || c == 0x3000
                || (c >= 0x3001 && c <= 0x303E)
                || (c >= 0x3040 && c <= 0x309F)
                || (c >= 0x30A0 && c <= 0x30FF)
                || (c >= 0x4E00 && c <= 0x9FFF)
                || (c >= 0xAC00 && c <= 0xD7AF)
                || (c >= 0xFE30 && c <= 0xFE4F)
                || (c >= 0xFFE0 && c <= 0xFFE6);
    }
    public static boolean isSpace(char c){
        return c == 0x0020 || c == 0x3000;
    }
}
