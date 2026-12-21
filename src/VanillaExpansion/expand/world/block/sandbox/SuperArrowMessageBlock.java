package VanillaExpansion.expand.world.block.sandbox;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.graphics.Layer;
import mindustry.type.Category;
import mindustry.world.blocks.logic.MessageBlock;
import mindustry.world.meta.BuildVisibility;

import static mindustry.Vars.*;

public class SuperArrowMessageBlock extends MessageBlock {
    public SuperArrowMessageBlock(String name){
        super(name);
        category = Category.logic;
        buildVisibility = BuildVisibility.worldProcessorOnly;
        targetable = false;
        privileged = true;
        clipSize = 800;
        drawDisabled = false;
    }
    public Color c1 = Color.valueOf("ff8080");
    public Color c2 = Color.valueOf("ffff00");
    public Color c3 = Color.valueOf("80ff80");
    public Color c4 = Color.valueOf("00ffff");
    public Color c5 = Color.valueOf("8080ff");
    public Color c6 = Color.valueOf("ff00ff");
    public class SuperArrowMessageBuild extends MessageBuild {
        public boolean seen = false;
        public float startTime = -1;
        @Override
        public void drawSelect(){
            super.drawSelect();
            if(!enabled || state.isEditor() || state.rules.allowEditWorldProcessors || headless || Vars.player == null) return;
            seen = true;
        }
        @Override
        public void draw(){
            super.draw();
            if(seen || !enabled || headless || state.isEditor() || Vars.player == null){
                startTime = -1;
                return;
            }
            drawSuperduperpooperscoopercoolarrows();
        }
        @Override
        public void write(Writes write){
            super.write(write);
            write.bool(seen);
        }
        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            seen = read.bool();
        }
        public void drawSuperduperpooperscoopercoolarrows(){
            if(!Core.settings.getBool("ve-super-message", true)) return;
            if(startTime < 0){
                startTime = Time.time;
            }
            float prog = startTime < 0 ? 0 : Mathf.clamp((Time.time - startTime) / 120f);
            if(prog <= 0) return;
            float a = (Time.time * 6f) % 180f;
            float l = 7 * tilesize;
            float offset = (4 + Mathf.sin(Time.time / 10f)) * tilesize;
            float cos = Mathf.cosDeg(a);
            float sin = Mathf.sinDeg(a);
            float b1 = 0.5f * Math.abs(cos);
            float b2 = 0.5f * sin;
            float ct = (Time.time % 120f) / 20f;
            Color c1 = getColor(ct + 2);
            Color c2 = getColor(ct + 1);
            Color c3 = getColor(ct);
            float fc1 = c1.cpy().lerp(Color.black, b1).toFloatBits();
            float fc2 = c2.cpy().lerp(Color.black, b1).toFloatBits();
            float fc3 = c3.cpy().lerp(Color.black, b1).toFloatBits();
            float sc1 = c1.cpy().lerp(Color.black, b2).toFloatBits();
            float sc2 = c2.cpy().lerp(Color.black, b2).toFloatBits();
            float sc3 = c3.cpy().lerp(Color.black, b2).toFloatBits();
            Draw.z(Layer.overlayUI - 0.5f);
            float dx = prog;
            float dy = prog;
            float ox = 0;
            float oy = dy * offset;
            for(int i = 0; i < 4; i++){
                float rot = Time.time * 0.5f + i * 90f;
                float x1 = 0.1f * l * dx * cos;
                float x2 = 0.5f * l * dx * sin;
                float x3 = 0.4f * x2;
                float y1 = 0;
                float y2 = l * dy;
                float y3 = 2 * y2;
                quad(ox + x1, oy + y1, fc1,
                        ox + x1 - x2, oy + y2, fc2,
                        ox + x1 + x2, oy + y2, fc2,
                        ox + x1, oy + y1, fc2, rot);
                quad(ox + x1 - x3, oy + y2, fc2,
                        ox + x1 - x3, oy + y3, fc3,
                        ox + x1 + x3, oy + y3, fc3,
                        ox + x1 + x3, oy + y2, fc2, rot);
                if(a < 90f){
                    quad(ox + x1, oy + y1, sc1,
                            ox - x1, oy + y1, sc1,
                            ox - x1 - x2, oy + y2, sc2,
                            ox + x1 - x2, oy + y2, sc2, rot);
                    quad(ox + x1 - x3, oy + y2, sc2,
                            ox - x1 - x3, oy + y2, sc2,
                            ox - x1 - x3, oy + y3, sc3,
                            ox + x1 - x3, oy + y3, sc3, rot);
                }else{
                    quad(ox + x1, oy + y1, sc1,
                            ox - x1, oy + y1, sc1,
                            ox - x1 + x2, oy + y2, sc2,
                            ox + x1 + x2, oy + y2, sc2, rot);
                    quad(ox + x1 + x3, oy + y2, sc2,
                            ox - x1 + x3, oy + y2, sc2,
                            ox - x1 + x3, oy + y3, sc3,
                            ox + x1 + x3, oy + y3, sc3, rot);
                }
            }
            Draw.z(Layer.blockUnder + 0.1f);
            Draw.blend(Blending.additive);
            float len = 40f * tilesize * prog;
            Color lc = getColor(Time.time * 0.03f);
            float c4 = lc.cpy().a(0.5f).toFloatBits();
            float c5 = lc.cpy().a(0f).toFloatBits();
            float rot = Time.time * -0.25f;
            for(int i = 0; i < 12; i++){
                float r1 = rot + i * 30f;
                float r2 = r1 + 15f;
                float x1 = x + len * Mathf.cosDeg(r1);
                float y1 = y + len * Mathf.sinDeg(r1);
                float x2 = x + len * Mathf.cosDeg(r2);
                float y2 = y + len * Mathf.sinDeg(r2);
                Fill.quad(x, y, c4, x, y, c4, x1, y1, c5, x2, y2, c5);
            }
            Draw.z(Layer.effect);
            Draw.color(lc);
            Lines.stroke(2f);
            float rs = (size + 1f + 0.5f * Mathf.sin(Time.time / 12f)) * tilesize;
            Lines.rect(x - rs * 0.5f, y - rs * 0.5f, rs, rs);
            Draw.color();
            Draw.blend();
        }
        public Color getColor(float ct){
            ct = ct % 6;
            return ct < 1 ? c1.cpy().lerp(c2, ct)
                    : (ct < 2 ? c2.cpy().lerp(c3, ct - 1)
                    : (ct < 3 ? c3.cpy().lerp(c4, ct - 2)
                    : (ct < 4 ? c4.cpy().lerp(c5, ct - 3)
                    : (ct < 5 ? c5.cpy().lerp(c6, ct - 4)
                    : c6.cpy().lerp(c1, ct - 5)))));
        }
        public float getAxisX(float x, float y, float rot){
            return x * Mathf.cosDeg(rot) - y * Mathf.sinDeg(rot);
        }
        public float getAxisY(float x, float y, float rot){
            return x * Mathf.sinDeg(rot) + y * Mathf.cosDeg(rot);
        }
        public void quad(float x1, float y1, float c1,
                         float x2, float y2, float c2,
                         float x3, float y3, float c3,
                         float x4, float y4, float c4, float rot){
            Fill.quad(x + getAxisX(x1, y1, rot), y + getAxisY(x1, y1, rot), c1,
                    x + getAxisX(x2, y2, rot), y + getAxisY(x2, y2, rot), c2,
                    x + getAxisX(x3, y3, rot), y + getAxisY(x3, y3, rot), c3,
                    x + getAxisX(x4, y4, rot), y + getAxisY(x4, y4, rot), c4);
        }
    }
}
