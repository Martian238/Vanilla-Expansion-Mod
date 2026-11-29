package VanillaExpansion.expand.world.block.mechanism.minigames;

import arc.Core;
import arc.audio.Sound;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import mindustry.entities.Units;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.meta.BuildVisibility;

import java.util.Arrays;

import static mindustry.Vars.headless;
import static mindustry.Vars.tilesize;

public class PressureSwitchBlock extends Block {
    public PressureSwitchBlock(String name) {
        super(name);
        update = true;
        targetable = false;
        underBullets = true;
        solid = false;
        category = Category.logic;
        placeableLiquid = true;
        noUpdateDisabled = false;
        drawDisabled = false;
        hasShadow = false;
    }

    public Sound downSound = Sounds.none;
    public Sound releaseSound = Sounds.none;
    public float soundVolume = 0.3f;
    public Color offColor = Color.valueOf("ff0000");
    public Color onColor = Color.valueOf("33ff00");
    public float offAlpha = 1f;
    public float onAlpha = 1f;
    public boolean glow = true;

    public boolean gameOnly = true;

    public TextureRegion colorRegion = new TextureRegion();
    public TextureRegion glowRegion = new TextureRegion();

    @Override
    public void init(){
        super.init();
        if(gameOnly){
            drawTeamOverlay = false;
            breakable = false;
            buildVisibility = BuildVisibility.sandboxOnly;
        }
    }
    @Override
    public void load(){
        super.load();
        if(headless) return;
        colorRegion = Core.atlas.find(name + "-color");
        glowRegion = Core.atlas.find(name + "-glow");
    }

    public class PressureSwitchBuild extends Building {
        public boolean down = false;
        public boolean lastDown = false;
        public float colorProg = 0;

        @Override
        public boolean collide(Bullet other){
            return gameOnly || destructible;
        }
        @Override
        public boolean canPickup(){
            return false;
        }

        public void detectGround(){
            float s = size * tilesize;
            float s2 = s + 8 * tilesize;
            down |= Units.anyEntities(x - s2 / 2, y - s2 / 2, s2, s2, u ->
                    !u.isFlying()
                            && (u instanceof MechUnit || u instanceof CrawlUnit || u instanceof TankUnit
                                    || u instanceof UnitWaterMove)
                            && Mathf.dst2(u.x, u.y, x, y) <= (s + u.hitSize) * (s + u.hitSize) / 4);
        }

        public void detectLegs(){
            float s = size * tilesize;
            float s2 = s + 32f * tilesize;
            float r = size * tilesize / 2f;
            down |= Units.anyEntities(x - s2 / 2, y - s2 / 2, s2, s2, u ->
                    u instanceof LegsUnit lu && Arrays.stream(lu.legs()).anyMatch(leg ->
                        !leg.moving && Mathf.dst2(leg.base.x, leg.base.y, x, y) <= r * r
                    ));
        }

        @Override
        public void updateTile(){
            down = false;
            detectGround();
            detectLegs();
            enabled = down;
            if(lastDown != down && !headless){
                if(down){
                    downSound.at(x, y, 1f, soundVolume);
                }else{
                    releaseSound.at(x, y, 1f, soundVolume);
                }
                lastDown = down;
            }
            colorProg = Mathf.approachDelta(colorProg, down ? 1 : 0, 0.05f);
            if(Float.isNaN(colorProg)){
                colorProg = down ? 1 : 0;
            }
        }

        @Override
        public void draw(){
            super.draw();
            Draw.color(offColor.cpy().lerp(onColor, colorProg));
            float a = Mathf.lerp(offAlpha, onAlpha, colorProg);
            if(glow){
                Drawf.light(x, y, size * tilesize, Draw.getColor(), a);
            }
            Draw.rect(colorRegion, x, y);
            Draw.blend(Blending.additive);
            Draw.alpha(a);
            Draw.rect(glowRegion, x, y);
            Draw.blend();
            Draw.alpha(1f);
            Draw.color();
        }
    }
}
