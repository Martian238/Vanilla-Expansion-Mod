package VanillaExpansion.expand.world.block.crux;
import VanillaExpansion.VanillaExpansionMod;
import VanillaExpansion.content.CustomFx;
import arc.Core;
import arc.audio.Sound;
import arc.files.Fi;
import arc.func.Cons;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.Texture;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.math.geom.Vec3;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Damage;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.effect.MultiEffect;
import mindustry.entities.effect.SoundEffect;
import mindustry.entities.effect.WaveEffect;
import mindustry.entities.effect.WrapEffect;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Groups;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.world.Tile;
import mindustry.world.blocks.LaunchAnimator;
import mindustry.world.blocks.defense.BaseShield;
import mindustry.world.blocks.environment.Floor;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.draw.DrawBlock;
import mindustry.world.draw.DrawDefault;

import static VanillaExpansion.InitEndfieldTitle.findPic;
import static mindustry.Vars.*;
public class ShockwaveCoreBlock extends CoreBlock {
    public float shockwaveShake = 35f;
    public float shockwaveShakeGlobal = 15f;
    public float blockingWallRange = 12f;
    public Sound warnSound = Sounds.none;
    public Sound hitUnitSound = Sounds.explosionPlasmaSmall;
    public Sound hitBlockSound = Sounds.explosion;
    public Effect hitBlockEffect = Fx.circleColorSpark;
    public Effect hitBlockSplashEffect = CustomFx.shockwaveSparks;
    public Effect hitUnitSplashEffect = CustomFx.shockwaveSparks;
    public Effect hitTerrainSplashEffect = CustomFx.shockwaveSparksSmall;
    public float chargeDuration = 420f;
    public float shockwaveDuration = 90f;
    public float maxWarmup = 60f;
    public Sound chargeSound = Sounds.none;
    public float chargeSoundDuration = 420f;
    public float chargeVolumeFrom = 0f;
    public float chargeVolumeTo = 1f;
    public float chargeVolumeGlobalFrom = 0f;
    public float chargeVolumeGlobalTo = 0.2f;
    public Sound subChargeSound = Sounds.none;
    public float subChargeSoundDuration = 420f;
    public float subChargeVolumeFrom = 1f;
    public float subChargeVolumeTo = 1f;
    public float subChargeVolumeGlobalFrom = 0.011f;
    public float subChargeVolumeGlobalTo = 0.011f;
    public boolean subChargeSlope = true;
    public Sound startChargeSound = Sounds.none;
    public float startChargeVolume = 0.7f;
    public Sound shockwaveSound = Sounds.drillImpact;
    public Effect shockwaveEffect = Fx.none;
    public Effect shockwaveGroundEffect = new MultiEffect(
            new WaveEffect(){{
                sides = 4;
                rotation = 45;
                sizeFrom = sizeTo = 20f * 1.414f;
                colorFrom = colorTo = Color.valueOf("f25555");
                lifetime = 60;
                strokeFrom = 4f;
                strokeTo = 0f;
            }},
            new SoundEffect(){{
                    effect = CustomFx.shockwaveHitGround;
                    sound = Sounds.shootBeamPlasma;
                    maxPitch = 1f;
                }}
    );
    public @Nullable Color genericColor;
    public Effect finalChargeEffect = Fx.none;
    public float finalCharge = 126f;
    public Effect chargeEffect1 = Fx.none;
    public float chargeEffect1ChanceBase = 0.25f;
    public float chargeEffect1End = 60f;
    public Effect chargeEffect2 = Fx.none;
    public float chargeEffect2Chance = 0.25f;
    public Effect chargeEffect3 = Fx.none;
    public float chargeEffect3Chance = 0.1f;
    public float selfHealPercent = 10;
    public TextureRegion screenEdgeRegion = new TextureRegion();
    public TextureRegion circleSoftRegion = new TextureRegion();
    public float darkOrbRadius = tilesize * 2f;
    public Sound waveWindSound = Sounds.none;
    private boolean screenEdgeLoaded = false;

    public ShockwaveCoreBlock(String name) {
        super(name);
        clipSize = 80000f;
        autoResetEnabled = false;
    }
    public DrawBlock drawer = new DrawDefault();
    @Override
    public void load(){
        super.load();
        if(headless) return;
        drawer.load(this);
        circleSoftRegion = Core.atlas.find("ve-circle-soft");
    }
    public void ESEL(){
        if(headless || screenEdgeLoaded) return;
        screenEdgeLoaded = true;
        Fi root = VanillaExpansionMod.modRoot;
        Fi fi = findPic(root, "shockwave-screen.png");
        if(fi == null) fi = Core.files.internal("titles/shockwave-screen.png");
        if(fi != null && fi.exists()){
            Texture tex = new Texture(fi);
            screenEdgeRegion = new TextureRegion(tex);
        }
    }
    public class ShockwaveCoreBuild extends CoreBuild implements LaunchAnimator{
        public WaveEffect shockwaveEffectGlobalPart(float f){
            return new WaveEffect(){{
                sides = 96;
                strokeFrom = 60f * f;
                strokeTo = 60f * f;
                sizeFrom = 1 + 30f * (1 - f);
                sizeTo = 400f * 36f + 30f * (1 - f);
                colorFrom = Color.valueOf("f25555").a(0.4f - 0.35f * f);
                colorTo = Color.valueOf("f25555").a(0.4f - 0.35f * f);
                layer = Layer.flyingUnit + 4f;
                interp = Interp.pow2In;
                lifetime = 30f * 6f;
                clip = sizeTo * 1.1f;
            }};
        }
        public Effect shockwaveEffectGlobal = CustomFx.shockwaveWave;
        private float screenEffectTimer = 0;
        private float shockwaveReleaseTimer = 0;
        private float screenEffectAlpha = 0;
        @Override
        public void draw(){
            ESEL();
            drawer.draw(this);
            if(thrusterTime > 0){
                float frame = thrusterTime;
                Draw.alpha(1f);
                drawThrusters(frame);
                Draw.rect(block.region, x, y);
                Draw.alpha(Interp.pow4In.apply(frame));
                drawThrusters(frame);
                Draw.reset();
                drawTeamTop();
            }else{
                if(enabled && !state.isEditor() && Vars.ui.hudfrag.shown){
                    //drawChargeBar();
                    Drawf.light(x, y, 80f, team.color, 1f);
                }
            }
            if(screenEffectAlpha > 0){
                Draw.color(team.color.cpy());
                Draw.alpha(screenEffectAlpha * screenEffectAlpha * 0.7f);
                Draw.z(Layer.endPixeled - 1f);
                Draw.blend(Blending.additive);
                if (!headless) {
                    Draw.rect(screenEdgeRegion, Core.camera.position.x, Core.camera.position.y,
                            Core.camera.width, Core.camera.height);
                }
                Draw.color();
                Draw.blend();
            }
            if(darkOrbRad > 0){
                Draw.color(team.color.cpy().lerp(Color.white, 0.15f + 0.15f * Mathf.sin(Time.time / 5f)));
                Draw.z(Layer.effect);
                float ox = x + darkOrbRad / darkOrbRadius * (state.isPaused() ? 0 : Mathf.range(1.5f));
                float oy = y + darkOrbRad / darkOrbRadius * (state.isPaused() ? 0 : Mathf.range(1.5f));
                Fill.circle(ox, oy, darkOrbRad);
                float max = 10;
                Draw.z(Layer.fogOfWar - 0.9f);
                Draw.color(Color.black);
                for(int i = 0; i < max; i++){
                    float r = darkOrbRad * 0.75f + darkOrbRad * 0.1f * (i / max);
                    float a = Mathf.pow(1f - i / max, 2f);
                    Draw.alpha(a);
                    Fill.circle(ox, oy, r);
                }
                if(darkOrbShine > 0){
                    Draw.color(team.color.cpy().lerp(Color.white, 0.5f * darkOrbShine));
                    Draw.alpha(darkOrbShine);
                    Draw.z(Layer.fogOfWar - 0.8f);
                    Draw.blend(Blending.additive);
                    Draw.rect(circleSoftRegion, x, y, darkOrbShine * 90 * tilesize, darkOrbShine * 2f * tilesize);
                    Draw.rect(circleSoftRegion, x, y, darkOrbShine * 2f * tilesize, darkOrbShine * 30f * tilesize);
                    Draw.blend();
                }
                Draw.color();
            }
            if(shockwaveWarmup > 0){
                float shadowProg = Mathf.clamp(shockwaveWarmup / maxWarmup);
                Draw.z(Layer.debris);
                Drawf.squareShadow(x, y, size * tilesize * 2.2f, shadowProg);
            }
        }
        private float shockwaveWarmup = 0f, shockwaveCharge = 0f;
        private Vec2 corePos = new Vec2(x, y);
        private boolean finalCharged = false, startCharged = false;
        private float darkOrbRad = 0, darkOrbShine = 0;
        @Override
        public void updateTile(){
            iframes -= delta();
            thrusterTime -= delta()/90f;

            screenEffectAlpha = 0;
            shockwaveReleaseTimer += delta();
            if(screenEffectTimer > 0) {
                float camD2 = 0;
                if (!headless) {
                    camD2 = Mathf.dst2(x, y, Core.camera.position.x, Core.camera.position.y);
                }
                float shockD = 400f * (shockwaveReleaseTimer / 30) * (shockwaveReleaseTimer / 30);
                float shockD2 = shockD * shockD;
                if (camD2 <= shockD2) {
                    screenEffectTimer -= delta();
                    screenEffectAlpha = screenEffectTimer / 120f;
                } else {
                    screenEffectAlpha = 1 - Mathf.clamp(((float) Math.sqrt(camD2) - shockD) / 400f);
                }
                if (!headless) {
                    float camD = (float) Math.sqrt(camD2);
                    float cos = (Core.camera.position.x - x) / camD;
                    float sin = (Core.camera.position.y - y) / camD;
                    float sx = x + cos * shockD;
                    float sy = y + sin * shockD;
                    Effect.shake(screenEffectAlpha * 8f, 10f, Core.camera.position);
                    Vars.control.sound.loop(waveWindSound, new Vec2(sx, sy), 0.5f, 0.6f + Mathf.clamp((camD - shockD) / 4000f, -0.1f, 0.1f));
                }
            }
            darkOrbRad = darkOrbShine = 0;
            if(enabled && !state.isEditor() && !(thrusterTime > 0)){
                if(shockwaveCharge > 60f){
                    if(shockwaveCharge < chargeDuration - finalCharge * 0.3f){
                        float prog = (shockwaveCharge - 60f) / (chargeDuration - finalCharge * 0.3f - 60f);
                        darkOrbRad = darkOrbRadius * (1 - (1 - prog) * (1 - prog));
                        if(!headless) {
                            if (Mathf.chanceDelta(0.1)) CustomFx.shockwaveOrbCurrent.at(x, y, darkOrbRad * 1.3f + Mathf.random(-1f, 2f), team.color);
                            if (Mathf.chanceDelta(Mathf.sinDeg(prog * prog * 180f) * 0.2f)) {
                                float randP = Mathf.random(4 * tilesize, 15 * tilesize);
                                float randRot = Mathf.range(180f);
                                float lx = x + Mathf.cosDeg(randRot) * randP;
                                float ly = y + Mathf.sinDeg(randRot) * randP;
                                CustomFx.shockwaveLightning.at(x, y, prog * 5, team.color, new Vec3(lx, ly, Mathf.random(8, 16) + prog * 8));
                                CustomFx.shockwaveSparksSmall.at(lx, ly, randRot, team.color);
                                Effect.shake(prog * 3f, 6f, lx, ly);
                                Damage.damage(team, lx, ly, prog * 3 * tilesize, Mathf.ceil(300 * prog), false, true);
                            }
                        }
                    }else{
                        float prog = (shockwaveCharge - (chargeDuration - finalCharge * 0.3f)) / (finalCharge * 0.3f);
                        darkOrbRad = darkOrbRadius * (1 - prog * prog * prog);
                        float shine = Mathf.sinDeg(Mathf.clamp(prog * 1.25f - 0.25f) * 180f);
                        darkOrbShine = shine * shine;
                    }
                }
                if(shockwaveWarmup < maxWarmup) {
                    shockwaveWarmup += delta();
                    if(shockwaveWarmup < 0) shockwaveWarmup = 0;
                }
                shockwaveCharge += delta();
                if(shockwaveCharge >= 1f && !startCharged){
                    if(!headless) startChargeSound.at(corePos, 1f, startChargeVolume);
                    startCharged = true;
                }
                if(finalCharge > 0 && shockwaveCharge >= (chargeDuration - finalCharge) && !finalCharged){
                    if(!headless) finalChargeEffect.at(x, y);
                    finalCharged = true;
                }
                if(shockwaveCharge >= chargeDuration) {
                    shockwaveRelease();
                    shockwaveCharge = - shockwaveDuration;
                    finalCharged = startCharged = false;
                }else if(!headless && shockwaveCharge > 0){
                    if(shockwaveCharge < chargeDuration - chargeEffect1End) {
                        if (Mathf.chanceDelta(Mathf.lerp(chargeEffect1ChanceBase, 1f, shockwaveCharge / chargeDuration))) {
                            chargeEffect1.at(x, y);
                        }
                        if(Mathf.chanceDelta(0.3 * Mathf.clamp(shockwaveCharge / 120f))) chargeLine(0);
                    }
                    if(Mathf.chanceDelta(Mathf.lerp(0f, chargeEffect2Chance, shockwaveCharge / chargeDuration))){
                        chargeEffect2.at(x, y, Mathf.range(180f));
                    }
                    if(Mathf.chanceDelta(Mathf.lerp(0f, chargeEffect3Chance, shockwaveCharge / chargeDuration))){
                        chargeEffect3.at(x, y, Mathf.range(180f));
                    }
                }
                if(shockwaveCharge > chargeDuration - chargeSoundDuration) {
                    corePos.x = x;
                    corePos.y = y;
                    if(!headless) Vars.control.sound.loop(chargeSound, corePos, Mathf.lerp(chargeVolumeFrom, chargeVolumeTo, Mathf.clamp((shockwaveCharge - chargeDuration + chargeSoundDuration) / chargeSoundDuration)));
                    if(!headless) Vars.control.sound.loop(chargeSound, Mathf.lerp(chargeVolumeGlobalFrom, chargeVolumeGlobalTo, Mathf.clamp((shockwaveCharge - chargeDuration + chargeSoundDuration) / chargeSoundDuration) * Mathf.clamp((shockwaveCharge - chargeDuration + chargeSoundDuration) / chargeSoundDuration) * Mathf.clamp((shockwaveCharge - chargeDuration + chargeSoundDuration) / chargeSoundDuration)));
                    float subProgress = Mathf.clamp((shockwaveCharge - chargeDuration + subChargeSoundDuration) / subChargeSoundDuration);
                    float subProgressGlobal = Mathf.clamp((shockwaveCharge - chargeDuration + subChargeSoundDuration) / subChargeSoundDuration) * Mathf.clamp((shockwaveCharge - chargeDuration + subChargeSoundDuration) / subChargeSoundDuration) * Mathf.clamp((shockwaveCharge - chargeDuration + subChargeSoundDuration) / subChargeSoundDuration);
                    if(!headless) Vars.control.sound.loop(subChargeSound, corePos, Mathf.lerp(subChargeVolumeFrom, subChargeVolumeTo, subProgress * (subChargeSlope ? 4f * (1f - subProgress) : 1f)), 1f);
                    if(!headless) Vars.control.sound.loop(subChargeSound, Mathf.lerp(subChargeVolumeGlobalFrom, subChargeVolumeGlobalTo, subProgressGlobal * (subChargeSlope ? 4f * (1f - subProgressGlobal) : 1f)));
                }
            }else{
                if(shockwaveWarmup > 0) {
                    shockwaveWarmup -= delta();
                    if(shockwaveWarmup > maxWarmup) shockwaveWarmup = maxWarmup;
                }
                shockwaveCharge = 0f;
                justReleased = false;
            }
        }
        public void chargeLine(float offset){
            if(headless) return;
            float rot = Mathf.range(270f);
            int len = Mathf.random(5, 30);
            float dr = rot / len;
            float sr = Mathf.range(180f);
            float sx = x + offset * Mathf.cosDeg(sr);
            float sy = y + offset * Mathf.sinDeg(sr);
            float stroke = tilesize * 2f * Mathf.clamp(len / 20f);
            float delay = 1f;
            for(int i = 0; i < len; i++){
                float dl = tilesize * 1f + Mathf.range(tilesize * 0.1f);
                sr += dr;
                float dx = dl * Mathf.cosDeg(sr);
                float dy = dl * Mathf.sinDeg(sr);
                CustomFx.shockwaveChargeLine.at(sx, sy, stroke, team.color, new Vec3(dx, dy, delay * (len - i)));
                //float mul = (dl + stroke) / dl;
                float mul = 1;
                sx += dx * mul;
                sy += dy * mul;
            }
        }

        public boolean justReleased = false;
        public float getProgress(){
            return !enabled ? 0 : (shockwaveCharge >= 0 ? shockwaveCharge / chargeDuration : shockwaveCharge / shockwaveDuration);
        }
        public void turnOff(){
            enabled = false;
        }
        public void turnOn(){
            enabled = true;
        }
        public boolean getReleased(){
            return justReleased && shockwaveCharge > -shockwaveDuration * 0.1f;
        }
        @Override
        public byte version(){
            return 3;
        }
        @Override
        public void write(Writes write){
            super.write(write);
            write.bool(enabled);
            write.f(shockwaveWarmup);
            write.f(shockwaveCharge);
            write.bool(justReleased);
            write.bool(startCharged);
            write.bool(finalCharged);
            write.f(shockwaveReleaseTimer);
        }
        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 3){
                enabled = read.bool();
                shockwaveWarmup = read.f();
                shockwaveCharge = read.f();
                justReleased = read.bool();
                startCharged = read.bool();
                finalCharged = read.bool();
                shockwaveReleaseTimer = read.f();
            }
        }

        public void shockwaveRelease(){
            if(!headless) {shockwaveSound.at(Core.camera.position, 1f, 2f);}
                shockwaveSound.at(x, y, 1f, 4f);
                shockwaveEffect.at(x, y);
                shockwaveEffectGlobal.at(x, y, 0f, team.color);
                shockwaveGroundEffect.at(x, y);
                Effect.shake(shockwaveShake, shockwaveShake * 1.5f, x, y);
            if(!headless) {Effect.shake(shockwaveShakeGlobal, shockwaveShakeGlobal * 5, Core.camera.position);}
            if(selfHealPercent > 0 && health < block.health){
                health += block.health * selfHealPercent / 100;
                if(health > block.health) health = block.health;
            }
            screenEffectTimer = 120f;
            shockwaveReleaseTimer = 0;
            shockwaveDamageNew();
            dustEffectsNew();
            squareEffectsNew();
            justReleased = true;
        }
        public void dustEffectsNew(){
            if(headless) return;
            float camArea = Core.camera.width * Core.camera.height;
            float antiDensity = tilesize * 8f;
            int amount = Mathf.ceil(camArea / (antiDensity * antiDensity));
            for(int i = 0; i < amount; i++){
                float ex = Core.camera.position.x + Mathf.range(Core.camera.width * 1.25f / 2);
                float ey = Core.camera.position.y + Mathf.range(Core.camera.height * 1.25f / 2);
                if(ex < 0 || ex > state.map.width * tilesize) continue;
                if(ey < 0 || ey > state.map.height * tilesize) continue;
                if(pointProtected(ex, ey, null)) continue;
                Floor floor = world.floorWorld(ex, ey);
                if(floor == null) continue;
                if(!floor.isLiquid) {
                    Time.run(getDelay(ex, ey), () -> {
                        Fx.breakProp.at(ex, ey, 3f + Mathf.range(1f), floor.mapColor);
                        hitTerrainSplashEffect.at(ex + Mathf.range(antiDensity), ey + Mathf.range(antiDensity), Mathf.radiansToDegrees * Mathf.atan2(ex - x, ey - y), team.color);
                    });
                }else{
                    Time.run(getDelay(ex, ey), () -> {
                        Fx.hitLiquid.at(ex, ey, 3f + Mathf.range(1f), floor.liquidDrop.color);
                        Sounds.stepWater.at(ex, ey, 0.7f, 0.02f);
                    });
                }
            }
        }
        public void squareEffectsNew(){
            if(headless) return;
            float camArea = Core.camera.width * Core.camera.height;
            float antiDensity = tilesize * 1.5f;
            int amount = Mathf.ceil(camArea / (antiDensity * antiDensity));
            for(int i = 0; i < amount; i++){
                float ex = Core.camera.position.x + Mathf.range(Core.camera.width * 1.25f / 2);
                float ey = Core.camera.position.y + Mathf.range(Core.camera.height * 1.25f / 2);
                if(ex < 0 || ex > state.map.width * tilesize) continue;
                if(ey < 0 || ey > state.map.height * tilesize) continue;
                if(pointProtected(ex, ey, null)) continue;
                Floor floor = world.floorWorld(ex, ey);
                if(floor == null) continue;
                Time.run(getDelay(ex, ey), () -> {
                    squareEffect(ex, ey);
                });
            }
        }
        private float squareDistancePrevious = 0;
        public void squareEffect(float x, float y){
            if(Mathf.chance(0.5)) return;
            Tile tile = world.tileWorld(x, y);
            if(tile != null && !pointProtected(x, y, null)) {
                CustomFx.shockwaveSquareParticle.at(x, y, Mathf.random(1, 4) / 2f, team.color);
            }
        }


        @Override
        public float warmup(){
            return Mathf.clamp(shockwaveWarmup / maxWarmup);
        }
        @Override
        public float progress(){
            return 1 - Mathf.clamp(shockwaveCharge / chargeDuration);
        }
        public void drawChargeBar(){
            if(headless) return;
            Draw.color(Color.black);
            Draw.alpha(1f);
            Draw.z(Layer.end - 10f);
            float w = Core.camera.width * 0.5f;
            float fs = Core.camera.width * 0.0001f;
            float h = Core.camera.height * 0.0246f;
            float dy = Core.camera.height * 0.425f;
            float thick = Core.camera.width * 0.005f;
            Fill.rect(Core.camera.position.x, Core.camera.position.y + dy, w, h);
            Draw.alpha(0.5f);
            Fill.rect(Core.camera.position.x, Core.camera.position.y + dy, w + thick * 2, h + thick * 2);
            Draw.color(Color.valueOf("f25555"));
            Draw.alpha(1f);
            Draw.z(Layer.end - 9.9f);
            Fill.rect(Core.camera.position.x - 0.5f * w * (progress()), Core.camera.position.y + dy, w * (1 - progress()), h);
            if(shockwaveCharge < 0){
                Draw.color(Color.valueOf("f25555").mul(2 -(shockwaveCharge + shockwaveDuration) / shockwaveDuration));
                Draw.alpha(1 -(shockwaveCharge + shockwaveDuration) / shockwaveDuration);
                Draw.z(Layer.end - 9.8f);
                Fill.rect(Core.camera.position.x, Core.camera.position.y + dy, w, h);
            }
            //Font font = VEFonts.novo;
            //font.draw("TEST", Core.camera.position.x,  Core.camera.position.y + dy, Color.white, fs, true, 1);
        }

        //逻辑重写后的方法
        //释放前扫出来的所有BaseShield
        private Seq<Building> baseShields = new Seq<>();
        //波的实际覆盖半径
        private float actualRange;
        //波扩散到actualRange的总时长
        private float waveTotalTime;
        //最大阻敌墙庇护距离
        private float maxBlockingWallDistance = 3 * blockingWallRange * tilesize;



        public void detectBaseShields(){
            //添加护盾投影仪
            baseShields.clear();
            for(Building b : Groups.build){
                if(b.block instanceof BaseShield bs && !baseShields.contains(b) && !isBlockingWall(bs)){
                    baseShields.add(b);
                }
            }
        }
        public boolean isBlockingWall(BaseShield bs){
            return bs.radius < bs.size * tilesize * 0.707f;
        }
        public void shockwaveDamageNew(){
            float xFar = Math.max(x, Math.abs(x - state.map.width * tilesize));
            float yFar = Math.max(y, Math.abs(y - state.map.height * tilesize));
            actualRange = (float) Math.sqrt(xFar * xFar + yFar * yFar) * 1.2f;
            waveTotalTime = (float) Math.sqrt(actualRange / 400f) * 30f;
            detectBaseShields();
            damageBuildingsNew();
            damageUnitsNew();
        }
        public float getDelay(float tx, float ty){
            //波的扩散是二次函数
            float d = Mathf.dst(tx - x, ty - y);
            return (float) (waveTotalTime * Math.sqrt(d / actualRange));
        }
        public float getDelay(float td){
            return (float) (waveTotalTime * Math.sqrt(td / actualRange));
        }
        public void damageBuildingsNew(){
            Units.nearbyBuildings(x, y, actualRange, buildingCons);
        }
        public void damageUnitsNew(){
            Units.nearby(null, x, y, actualRange, unitCons);
        }
        public Cons<Building> buildingCons = b -> {
            dealBuilding(b);
        };
        public void dealBuilding(Building b){
            //log("dealing: " + b.block.localizedName + " of " + b.team.localized());
            if(b.team == team || b instanceof CoreBlock.CoreBuild) return;
            //log("vaild target, continue dealing");
            if(b.block instanceof BaseShield bs && b.efficiency >= 0.01f){
                //log("target is a BaseShield");
                //是启动的护盾投影仪或阻敌墙则固定受到百分比伤害
                float d = Mathf.dst(b.x - x, b.y - y);
                Time.run(getDelay(d), () -> {
                    //log(b.block.localizedName + " damaging as BaseShield");
                    if(b.dead()) return;
                    float damage = Math.min(bs.health * 0.5f, bs.health * 0.1f + 5000f * Mathf.clamp(1 - d / actualRange));
                    if(headless) return;
                    if(b.health >= damage) {
                        WaveEffect blockEffect = new WaveEffect() {{
                            sides = bs.sides;
                            sizeFrom = bs.radius;
                            sizeTo = bs.radius * 1.25f + tilesize;
                            strokeFrom = Math.min(8f, 4f * bs.radius / 14);
                            strokeTo = 0f;
                            colorFrom = colorTo = b.team.color;
                            clip = bs.radius * 2;
                            lifetime = 90f;
                        }};
                        blockEffect.at(b.x, b.y);
                        hitBlockSound.at(b.x, b.y);
                        Sounds.shieldHit.at(b.x, b.y);
                    }else{
                        WaveEffect blockFailEffect = new WaveEffect() {{
                            sides = bs.sides;
                            sizeFrom = bs.radius;
                            sizeTo = bs.radius * 1.25f + tilesize;
                            strokeFrom = Math.min(8f, 4f * bs.radius / 14);
                            strokeTo = 0f;
                            colorFrom = colorTo = team.color;
                            clip = bs.radius * 2;
                            lifetime = 90f;
                        }};
                        blockFailEffect.at(b.x, b.y);
                        hitBlockEffect.at(b.x, b.y, 0f, team.color);
                        hitBlockSplashEffect.at(b.x, b.y, Mathf.radiansToDegrees * Mathf.atan2(b.x - x, b.y - y), team.color, b.block.size * tilesize + tilesize);
                        Effect.shake(Math.min(16f, b.block.size * 2), 30f, b.x, b.y);
                        hitBlockSound.at(b.x, b.y);
                        if(isBlockingWall(bs)){
                            Sounds.shieldBreakSmall.at(b.x, b.y, 1f, 0.5f);
                        }else{
                            Fx.massiveExplosion.at(b.x, b.y);
                            Sounds.shieldBreak.at(b.x, b.y);
                        }
                    }
                    b.damagePierce(damage);
                });
            }else{
                //log("target is an ordinary building");
                //其他建筑则检测是否受到保护
                float d = Mathf.dst(b.x - x, b.y - y);
                Time.run(getDelay(d), () -> {
                    if(b.dead()) return;
                    boolean isProtected = false;
                    if(pointProtected(b.x, b.y, b.team)) {
                        //log(b.block.localizedName + " center protected");
                        isProtected = true;
                        for (int i = 0; i < Mathf.ceil(b.block.size / 2f); i++) {
                            float m = tilesize * (i + 1);
                            if (b.block.size % 2 == 0 || i > 0) {
                                if (!pointProtected(b.x + m, b.y + m, b.team)
                                        || !pointProtected(b.x + m, b.y - m, b.team)
                                        || !pointProtected(b.x - m, b.y - m, b.team)
                                        || !pointProtected(b.x - m, b.y + m, b.team)) {
                                    isProtected = false;
                                    break;
                                }
                            } else {
                                if (!pointProtected(b.x, b.y, b.team)) isProtected = false;
                            }
                        }
                    }
                    if(!isProtected){
                        //log(b.block.localizedName + " not protected, damaging as common");
                        //对建筑造成伤害
                        b.damagePierce(b.block.health * 0.1f + 5000f * Mathf.clamp(1 - d / actualRange));
                        if(headless) return;
                        hitBlockEffect.at(b.x, b.y, 0f, team.color);
                        hitBlockSplashEffect.at(b.x, b.y, Mathf.radiansToDegrees * Mathf.atan2(b.x - x, b.y - y), team.color, b.block.size * tilesize + tilesize);
                        Effect.shake(Math.min(16f, b.block.size * 2), 30f, b.x, b.y);
                        hitBlockSound.at(b.x, b.y);
                    }
                    //log(b.block.localizedName + " is safe");
                });
            }
        }
        public Cons<Unit> unitCons = u -> {
            dealUnit(u);
        };
        public void dealUnit(Unit u){
            if(u.team == team) return;
            float d = Mathf.dst(u.x - x, u.y - y);
            Time.run(getDelay(d), () -> {
                boolean isProtected = false;
                float damageMul = 1;
                if(pointProtected(u.x, u.y, u.team)) {
                    isProtected = true;
                    damageMul = 0;
                    int semiSize = Mathf.floor(u.type.hitSize / (2 * tilesize));
                    for (int i = 0; i < semiSize; i++) {
                        float m = (i + 1) * 0.5f * (u.type.hitSize - tilesize) / semiSize;
                        if (!pointProtected(u.x + m, u.y + m, u.team)
                                || !pointProtected(u.x + m, u.y - m, u.team)
                                || !pointProtected(u.x - m, u.y - m, u.team)
                                || !pointProtected(u.x - m, u.y + m, u.team)) {
                            isProtected = false;
                            damageMul = 0.9f - (0.7f * i / semiSize);
                            break;
                        }
                    }
                }
                if(!isProtected){
                    //伤害单位
                    if(u.dead()) return;
                    u.vel.x = u.vel.x + ((u.x - x) / d) * Mathf.clamp(128 / u.hitSize) * 6f * damageMul;
                    u.vel.y = u.vel.y + ((u.y - y) / d) * Mathf.clamp(128 / u.hitSize) * 6f * damageMul;
                    if(damageMul >= 1){
                        u.kill();
                    }else{
                        u.damagePierce(u.type.health * damageMul + 10f * u.type.hitSize);
                    }
                    if(headless) return;
                    hitUnitSplashEffect.at(u.x, u.y, Mathf.radiansToDegrees * Mathf.atan2(u.x - x, u.y - y), team.color, u.type.hitSize + tilesize);
                    Effect.shake(Math.min(16f, u.type.hitSize / 6), 30f, u.x, u.y);
                    hitUnitSound.at(u.x, u.y);
                }
            });
        }
        public boolean pointProtected(float px, float py, Team pteam){
            //某一点是否被保护
            //先看在不在盾里
            for(Building bs : baseShields){
                if((pteam == null || bs.team == pteam) && bs.team != team && bs.efficiency >= 0.01f && bs.block instanceof BaseShield bsb){
                    float r = bsb.radius * bs.efficiency;
                    if(Mathf.dst2(px - bs.x, py - bs.y) < r * r){
                        return true;
                    }
                }
            }
            //到波源的一段路径上有没有阻敌墙
            float d = Mathf.dst(px, py, x, y);
            float dx = (x - px) / d;
            float dy = (y - py) / d;
            float step = 0.45f * tilesize;
            for(int i = 1; i * step <= maxBlockingWallDistance; i ++){
                Tile tile = world.tileWorld(px + i * step * dx, py + i * step * dy);
                if(tile == null) continue;
                Building build = tile.build;
                if(build != null && build.block instanceof BaseShield bs && (pteam == null || build.team == pteam) && build.team != team && isBlockingWall(bs) && i * step <= bs.size * blockingWallRange * tilesize * build.efficiency){
                    return true;
                }
            }
            return false;
        }



        //垃圾桶
        /*
        public void checkSafeArea(){
            Arrays.fill(core.safeAngles, -361f);
            Arrays.fill(core.safeDistance, -1f);
            for(int j = 0; j < core.safeTiles.length; j++ ){
                Arrays.fill(safeTiles[j], -1f);
            }
            for(Building b : Groups.build){
                if(b.block instanceof BaseShield bsb && b.team != core.team && b.efficiency > 0.1f){
                    float r = Math.max(bsb.radius, b.block.size * tilesize * 0.707f);
                    float d = Math.max(r + tilesize, core.getDistance(b.x, b.y, core.x, core.y));
                    float dir = core.angleStandardize(Mathf.radiansToDegrees * Mathf.atan2(b.x - core.x, b.y - core.y));
                    float angle = (float) (Mathf.radiansToDegrees * Math.asin(r / d));
                    float dirFrom = core.angleStandardize(dir - angle);
                    float dirTo = core.angleStandardize(dir + angle);
                    for(int i = 0; i < 3600; i++){
                        float dirI = i * 0.1f;
                        if((dirI >= dirFrom && dirI <= dirTo) || (dirFrom > dirTo && (dirI >= dirFrom || dirI <= dirTo))){
                            core.safeAngles[i] = dirI;
                            float angleDist = Angles.angleDist(dir, dirI);
                            float sinB = Mathf.sinDeg(angleDist) * d / r;
                            float angleB = (float) (180f - (Math.asin(sinB) * Mathf.radiansToDegrees));
                            float angleC = 180f - angleB - angleDist;
                            float safeD = d * Mathf.sinDeg(angleC) / sinB;
                            if(safeD > 40f) {
                                Time.run((float) (Math.sqrt(safeD / core.shockwaveRadius) * (coreBlock.shockwaveDuration)),
                                        () -> {
                                            coreBlock.hitTerrainSplashEffect.at(Mathf.cosDeg(dirI) * safeD + core.x, Mathf.sinDeg(dirI) * safeD + core.y, dirI, b.team.color);
                                        });
                            }
                            if(!coreBlock.safeAreaLimited) {
                                if (core.safeDistance[i] > safeD || core.safeDistance[i] <= 0) {
                                    core.safeDistance[i] = safeD;
                                }
                            }else{
                                float safeRange = 0f;
                                if(bsb.radius >= b.block.size * tilesize * 0.707f) {
                                    float roundAngle = 180f - 2 * (180f - angleB);
                                    float rountCutLength = (float) Math.sqrt((2 - 2 * Mathf.cosDeg(roundAngle)) * r * r);
                                    safeRange = 2 * rountCutLength;
                                }else{
                                    safeRange = 80f * b.block.size + b.block.size * tilesize;
                                }
                                int iiiR = 0;
                                for(int iii = 0; true; iii += 1){
                                    //Log.info(core.safeTiles[i][iii]);
                                    if (iii >= 798) {
                                        iiiR = -1;
                                        break;
                                    }else if (core.safeTiles[i][iii] <= 0) {
                                        iiiR = iii;
                                        break;
                                    }
                                }
                                //Log.info(dirI + " " + safeRange + " " + iiiR);
                                if(iiiR >= 0){
                                    core.safeTiles[i][iiiR] = safeD;
                                    core.safeTiles[i][iiiR + 1] = safeD + safeRange;
                                }
                            }
                            //Log.info("Safe added: " + dirI + ", " + safeD + ", B=" + angleB + ", C=" + angleC + ", Dist=" + angleDist + ", sinB=" + sinB);
                        }
                    }
                }
            }
        }
        public void damageBuildings(){
            for(Building b : Groups.build){
                if(b.team != core.team && !(b.block instanceof CoreBlock)){
                    if(!core.isProtectedBuilding(b) || b.block instanceof BaseShield){
                        float d = core.getDistance(core.x, core.y, b.x, b.y);
                        if(!(b.block instanceof BaseShield && b.efficiency > 0.1f)) {
                            WaveEffect killEffect = new WaveEffect() {{
                                sizeFrom = sizeTo = (float) (b.block.size * tilesize);
                                sides = 4;
                                rotation = 45;
                                colorFrom = Color.valueOf("f25555");
                                colorTo = Color.valueOf("f2555500");
                                lifetime = (float) (Math.sqrt(d / core.shockwaveRadius) * (coreBlock.shockwaveDuration));
                                strokeFrom = strokeTo = 0.5f * (float) (2 * Math.min(4, Math.sqrt(b.block.size)));
                            }};
                            killEffect.at(b.x, b.y);
                        }
                        Time.run((float) (Math.sqrt(d / core.shockwaveRadius) * (coreBlock.shockwaveDuration)), () -> {
                            coreBlock.hitBlockSound.at(b.x, b.y, 1f, 0.67f * b.block.size);
                            Effect.shake(coreBlock.hitBlockShakeBase * b.block.size * Mathf.clamp(1 - d / shockwaveRadius + 0.125f), Math.min(30f, coreBlock.hitBlockShakeBase * b.block.size * 2), b.x, b.y);
                            if(b.block instanceof BaseShield bs && b.efficiency > 0.1f) {
                                b.damagePierce(Math.min(b.block.health * 0.5f, b.block.health * 0.1f + 5000f * Mathf.clamp(1 - d / shockwaveRadius)));
                                WaveEffect blockEffect = new WaveEffect(){{
                                    sides = bs.sides;
                                    sizeFrom = bs.radius;
                                    sizeTo = bs.radius * 1.25f + tilesize;
                                    strokeFrom = Math.min(8f, 4f * bs.radius / 14);
                                    strokeTo = 0f;
                                    colorFrom = colorTo = b.team.color;
                                    clip = bs.radius * 2;
                                    lifetime = 90f;
                                }};
                                blockEffect.at(b.x, b.y);
                            }else{
                                coreBlock.hitBlockEffect.at(b.x, b.y, 0f, core.team.color);
                                coreBlock.hitBlockSplashEffect.at(b.x, b.y, Mathf.radiansToDegrees * Mathf.atan2(b.x - core.x, b.y - core.y), core.team.color);
                                b.damagePierce(b.block.health * 0.1f + 5000f * Mathf.clamp(1 - d / shockwaveRadius));
                            }
                        });
                    }
                }
            }
        }
        public boolean isProtectedBuilding(Building b){
                float d = getDistance(b.x, b.y, core.x, core.y);
                float au = Mathf.radiansToDegrees * Mathf.atan2(b.x - core.x, b.y - core.y);
                au = core.angleStandardize(au);
                boolean b1 = false;
                for(int ii = 0; ii < 3600; ii++){
                    if(Angles.angleDist(core.safeAngles[ii], au) < 0.1f){
                        if(!safeAreaLimited) {
                            if (core.safeDistance[ii] <= d && core.safeDistance[ii] > 0) {
                                b1 = true;
                            }
                        }else{
                            if(core.safeTiles[ii][0] > 0) {
                                for (int iii = 0; true; iii += 2) {
                                    if (core.safeTiles[ii][iii] <= 0 || iii >= 798) {
                                        break;
                                    } else if (d >= core.safeTiles[ii][iii] && d <= core.safeTiles[ii][iii + 1]) {
                                        b1 = true;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
                if(!b1) return false;
            return true;
        }
        public static final Cons<Unit> unitConsumer = u -> {
            if(!core.isProtected(u) && !u.dead()){
                float d = core.getDistance(core.x, core.y, u.x, u.y);
                WaveEffect killEffect = new WaveEffect(){{
                    sizeFrom = sizeTo = (float) (u.type.hitSize * 1.4);
                    sides = 4;
                    colorFrom = Color.valueOf("f25555");
                    colorTo = Color.valueOf("f2555500");
                    lifetime = (float) (Math.sqrt(d / core.shockwaveRadius) * (coreBlock.shockwaveDuration));
                    strokeFrom = strokeTo = (float) (2 * Math.min(3.5f, 0.5f * Math.sqrt(u.type.hitSize / tilesize)));
                }};
                killEffect.at(u.x, u.y);
                coreBlock.warnSound.at(u.x, u.y);
                Time.run((float) (Math.sqrt(d / core.shockwaveRadius) * (coreBlock.shockwaveDuration)),
                        () -> {
                    coreBlock.hitUnitSound.at(u.x, u.y, 1f, Mathf.clamp(u.hitSize / 40));
                    Effect.shake(coreBlock.hitUnitShakeBase * u.hitSize / tilesize, Math.min(30f, u.hitSize * 2), u.x, u.y);
                    if(u.type.killable) {
                        u.damage(1f);
                        u.vel.x = u.vel.x + ((u.x - core.x) / d) * Mathf.clamp(128 / u.hitSize) * 6f;
                        u.vel.y = u.vel.y + ((u.y - core.y) / d) * Mathf.clamp(128 / u.hitSize) * 6f;
                        u.health(0f);
                    }else{
                        u.remove();
                    }
                });
            }
        };
        public void specialKill(Unit u){
            for(Unit ug : Groups.unit){
                if(ug == u){

                }
            }
        }
        public boolean isProtected(Unit u){
            if(u.team == core.team) return true;
            if(u.type.hidden && !u.isMissile()) return true;
            int t = u.type.hitSize <= 8? 1 : (int) Math.floor(u.type.hitSize / 8);
            for(int i = 0; i < t; i++){
                float dx = Mathf.range(u.type.hitSize / 2);
                float dy = Mathf.range(u.type.hitSize / 2);
                if(i == 0){
                    dx = dy = 0;
                }
                float d = getDistance(u.x + dx, u.y + dy, core.x, core.y);
                float au = Mathf.radiansToDegrees * Mathf.atan2(u.x + dx - core.x, u.y + dy - core.y);
                au = core.angleStandardize(au);
                //Log.info("Unit point angle: " + au);
                boolean b1 = false;
                for(int ii = 0; ii < 3600; ii++){
                    if(Angles.angleDist(core.safeAngles[ii], au) < 0.1f){
                        if(!coreBlock.safeAreaLimited) {
                            if (core.safeDistance[ii] <= d && core.safeDistance[ii] > 0) {
                                b1 = true;
                            }
                        }else{
                            if(core.safeTiles[ii][0] > 0) {
                                for (int iii = 0; true; iii += 2) {
                                    if (iii >= 798 || core.safeTiles[ii][iii] <= 0) {
                                        break;
                                    } else if (d >= core.safeTiles[ii][iii] && d <= core.safeTiles[ii][iii + 1]) {
                                        b1 = true;
                                        break;
                                    }
                                }
                            }
                        }
                    }
                }
                if(!b1) return false;
            }
            return true;
        }
        public void squareEffects(){
            if(headless) return;
            float shockD = 400f * (shockwaveReleaseTimer / 30) * (shockwaveReleaseTimer / 30);
            float gap = 1.2f * tilesize;
            if(shockD > actualRange || Math.abs(shockD - squareDistancePrevious) < gap) return;
            float shockD2 = shockD * shockD;
            float camFur2 = Mathf.dst2(Math.abs(Core.camera.position.x - x) + Core.camera.width,
                    Math.abs(Core.camera.position.y - y) + Core.camera.height);
            float camNear2 = Mathf.dst2(Math.max(Math.abs(Core.camera.position.x - x) - Core.camera.width, 0),
                    Math.max(Math.abs(Core.camera.position.y - y) - Core.camera.height, 0));
            if(shockD2 > camNear2 && shockD2 < camFur2){
                float camP = Mathf.atan2(Core.camera.position.x - x, Core.camera.position.y - y) * Mathf.radiansToDegrees;
                squareEffect(x + shockD * Mathf.cosDeg(camP), y + shockD * Mathf.sinDeg(camP));
                boolean inCam = true;
                float angleAdd = (float) Math.asin(Mathf.clamp(gap / shockD));
                float camL = Core.camera.position.x - Core.camera.width / 2;
                float camR = Core.camera.position.x + Core.camera.width / 2;
                float camU = Core.camera.position.y + Core.camera.height / 2;
                float camD = Core.camera.position.y - Core.camera.height / 2;
                for(int i = 1; inCam; i++){
                    float angle1 = camP + i * angleAdd;
                    float angle2 = camP - i * angleAdd;
                    float sx1 = x + shockD * Mathf.cosDeg(angle1);
                    float sy1 = y + shockD * Mathf.sinDeg(angle1);
                    float sx2 = x + shockD * Mathf.cosDeg(angle2);
                    float sy2 = y + shockD * Mathf.sinDeg(angle2);
                    if(sx1 < camL || sx1 > camR || sx2 < camL || sx2 > camR
                    || sy1 < camD || sy1 > camU || sy2 < camD || sy2 > camU) inCam = false;
                    squareEffect(sx1, sy1);
                    squareEffect(sx2, sy2);
                    if(i * angleAdd >= 180) inCam = false;
                }
                squareDistancePrevious = shockD;
            }
        }
         */
    }
}
