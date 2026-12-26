package VanillaExpansion.ui;

import arc.Core;
import arc.graphics.Texture;
import arc.graphics.g2d.Font;
import arc.graphics.g2d.TextureRegion;
import arc.math.geom.Vec2;
import arc.struct.ObjectIntMap;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Reflect;
import arc.util.Scaling;
import mindustry.Vars;
import mindustry.ctype.ContentType;
import mindustry.ctype.UnlockableContent;
import mindustry.ui.Fonts;

import static mindustry.ui.Fonts.registerIcon;

public class VEFontIcons {

    public static ObjectMap<String, Character> emojiMap = new ObjectMap<>();

    public static void load(){

        if(Fonts.def == null || Fonts.outline == null){
            Log.err("Fonts not loaded");
            return;
        }

        ContentType[] types = {ContentType.status, ContentType.unit};
        int startChar = 0xE000 + 1;
        int endChar = 0xF8FF;
        int size = (int)(Fonts.def.getData().lineHeight/Fonts.def.getData().scaleY);
        Seq<Font> fonts = Seq.with(Fonts.def, Fonts.outline);
        emojiMap.clear();

        int id = startChar;
        for(var type : types){
            for(var cont : Vars.content.getBy(type)){
                if(cont instanceof UnlockableContent u && u.name.startsWith("ve-")){


                    TextureRegion region = u.uiIcon != null ? u.uiIcon : u.fullIcon;
                    if(region == null) continue;

                    Font.Glyph glyph = new Font.Glyph();
                    boolean available = false;
                    while(!available){
                        if(Fonts.def.getData().getGlyph((char)id) == null) available = true;
                        if(Fonts.def.getData().getGlyph((char)id) == Fonts.def.getData().missingGlyph) available = true;
                        if(!Fonts.def.getData().hasGlyph((char)id)) available = true;
                        id++;
                    }
                    if(id > endChar) break;
                    glyph.id = id;
                    glyph.srcX = 0;
                    glyph.srcY = 0;
                    int wsize = (int) (size);
                    int hsize = (int) (size);
                    Vec2 out = Scaling.fit.apply(region.width, region.height, wsize, hsize);
                    glyph.width = (int) out.x;
                    glyph.height = (int) out.y;
                    glyph.u = region.u;
                    glyph.v = region.v2;
                    glyph.u2 = region.u2;
                    glyph.v2 = region.v;
                    glyph.xoffset = 0;
                    glyph.yoffset = -hsize;
                    glyph.xadvance = (int) (wsize);
                    glyph.kerning = null;
                    glyph.fixedWidth = true;
                    glyph.page = 0;
                    int finalId = id;
                    fonts.each(f -> f.getData().setGlyph(finalId, glyph));
                    try {
                        ObjectIntMap<String> unicode = Reflect.get(Fonts.class, "unicodeIcons");
                        unicode.put(u.name, finalId);
                        ObjectMap<String, String> string = Reflect.get(Fonts.class, "stringIcons");
                        string.put(u.name,((char) (int) finalId)+"");
                        emojiMap.put(u.name, (char)finalId);
                    } catch (Exception ignored) {}
                    id++;
                    if(id > endChar) break;
                }
            }
            if(id > endChar) break;
        }
    }
}
