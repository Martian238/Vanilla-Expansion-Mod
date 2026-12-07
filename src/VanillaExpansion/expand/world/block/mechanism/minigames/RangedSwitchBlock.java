package VanillaExpansion.expand.world.block.mechanism.minigames;

import arc.Core;
import arc.audio.Sound;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.logic.LAccess;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.meta.BuildVisibility;

import static mindustry.Vars.*;
import static mindustry.Vars.world;

public class RangedSwitchBlock extends MinigameBlock {
    public RangedSwitchBlock(String name) {
        super(name);
        configurable = true;
        autoResetEnabled = false;
        configureSound = Sounds.none;
        solid = true;

        config(Boolean.class, (RangedSwitchBuild entity, Boolean b) -> entity.enabled = b);
    }

    public float range = 16f;
    public Sound switchSound = Sounds.none;
    public float soundVolume = 0.3f;
    public Color offColor = Color.valueOf("ff0044");
    public Color onColor = Color.valueOf("22ff33");
    public float offAlpha = 0.5f;
    public float onAlpha = 0.5f;
    public boolean glow = true;
    public boolean displayRange = true;
    /** 一次性，被逻辑块设置后重置状态 */
    public boolean once = false;

    public TextureRegion onColorRegion = new TextureRegion();
    public TextureRegion onGlowRegion = new TextureRegion();
    public TextureRegion offColorRegion = new TextureRegion();
    public TextureRegion offGlowRegion = new TextureRegion();

    @Override
    public void load(){
        super.load();
        if(headless) return;
        onColorRegion = Core.atlas.find(name + "-color-on");
        onGlowRegion = Core.atlas.find(name + "-glow-on");
        offColorRegion = Core.atlas.find(name + "-color-off");
        offGlowRegion = Core.atlas.find(name + "-glow-off");
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, range, Pal.accent);
    }

    @Override
    public void init(){
        super.init();
        clipSize = Math.max(range, size * tilesize);
    }

    public class RangedSwitchBuild extends MinigameBlockBuild {
        public boolean used = false;

        @Override
        public boolean configTapped(){
            if(!playerWithin()) return false;
            if(!headless) switchSound.at(x, y, 1f, soundVolume);
            if(used) return false;
            configure(!enabled);
            used = once;
            return false;
        }

        public boolean playerWithin(){
            return Vars.player != null && Mathf.dst2(Vars.player.x, Vars.player.y, x, y) <= range * range;
        }

        @Override
        public void updateTile(){
            if((Core.input.keyTap(KeyCode.mouseRight) || Core.input.keyTap(KeyCode.k)) && playerWithin()){
                configTapped();
            };
        }

        @Override
        public void control(LAccess type, double p1, double p2, double p3, double p4) {
            if (type == LAccess.enabled) {
                enabled = !Mathf.zero((float)p1);
                used = false;
            }
        }

        @Override
        public void draw(){
            super.draw();
            Draw.color(enabled ? onColor : offColor);
            float a = enabled ? onAlpha : offAlpha;
            if(glow){
                Drawf.light(x, y, size * tilesize, Draw.getColor(), a * 0.5f);
            }
            Draw.rect(enabled ? onColorRegion : offColorRegion, x, y);
            if(displayRange && !used){
                Lines.stroke(1f);
                float z = Draw.z();
                Draw.alpha(0.2f);
                Draw.z(Layer.blockUnder + 0.1f);
                Lines.circle(x, y, range);
                Draw.alpha(0.1f);
                Fill.circle(x, y, range - 0.5f);
                Draw.z(z);
            }
            Draw.blend(Blending.additive);
            Draw.alpha(a);
            Draw.rect(enabled ? onGlowRegion : offGlowRegion, x, y);
            Draw.blend();
            Draw.alpha(1f);
            Draw.color();
        }

        @Override
        public byte version(){
            return 2;
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);

            if(revision == 2){
                enabled = read.bool();
                used = read.bool();
            }
        }

        @Override
        public void write(Writes write){
            super.write(write);

            write.bool(enabled);
            write.bool(used);
        }
    }
}
