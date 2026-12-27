package VanillaExpansion.expand.units;

import VanillaExpansion.content.VEJSUnitTypes;
import arc.func.Cons;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Time;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.entities.part.DrawPart;
import mindustry.entities.units.WeaponMount;
import mindustry.game.Team;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.type.UnitType;
import mindustry.type.Weapon;

import static mindustry.Vars.headless;
import static mindustry.Vars.tilesize;

public class MetaWeapon extends Weapon {
    public MetaWeapon(){
        mountType = MetaWeaponMount::new;
        reload = (22f + 98f + 45f) / 2;
        shake = 12f;
        mirror = false;
        rotate = true;
        rotateSpeed = 90;
        shootY = 0;
    }

    public float detectInterval = 60f;
    public float detectRange = 30f * tilesize;
    public float defaultLevel = 0.5f;
    public float levelRising = 0.5f;
    public UnitType detectType = VEJSUnitTypes.metaUnit;
    public int defaultShots = 1;
    public int levelUpShots = 1;
    public int maxShots = 3;
    public float shotInterval = 15f;
    public float pauseDuration = 45f;
    public float chargeDuration = 98f;
    public float chargeSoundVolume = 1f;
    public float chargeShake = 6f;
    public float orbSize = 12.5f;
    public Color color = Color.valueOf("98ffa9");
    public float actualReload = 22f;

    public class MetaWeaponMount extends WeaponMount {
        public MetaWeaponMount(Weapon w){super(w);}

        public float detectTimer = 0;
        public float level = 1;
        public float shotTimer = 0;
        public float nextShotTime = 0;
        public boolean shootingShots = false;
        public int shotsSet = 0;
        public int shotsPrepared = 0;
        public int shotsTurnsPrepared = 0;
        public float orbProg = 0;
        public float chargeProg1 = 0;
        public float chargeProg2 = 0;

        private Seq<Unit> units = new Seq<>();
        private Unit self = null;
        public Cons<Unit> consUnit = u -> {
            if(u.type == detectType && u != self){
                units.add(u);
            }
        };
    }

    @Override
    public void update(Unit u, WeaponMount wm){
        if(wm instanceof MetaWeaponMount w){
            updateMeta(u, w);
        }else{
            super.update(u, wm);
        }
    }

    public void updateMeta(Unit u, MetaWeaponMount w){
        w.detectTimer += Time.delta;
        if(w.detectTimer >= detectInterval){
            w.detectTimer = 0;
            detect(u, w);
        }
        float
                mountX = u.x + Angles.trnsx(u.rotation - 90, x, y),
                mountY = u.y + Angles.trnsy(u.rotation - 90, x, y);
        if(w.rotate) w.rotation = Mathf.atan2(w.aimX - mountX, w.aimY - mountY) * Mathf.radiansToDegrees;
        if(!w.shootingShots) {
            w.reload = Math.max(w.reload - Time.delta, 0);
            w.shotTimer = 0;
            w.nextShotTime = chargeDuration;
            w.shotsPrepared = w.shotsSet = getShots(u, w);
            w.shotsTurnsPrepared = 2;
            w.orbProg = w.chargeProg1 = w.chargeProg2 = 0;
            if(w.reload <= 0.0001 && w.shoot) w.shootingShots = true;
        }else{
            if(w.shotTimer <= 0 && !headless) chargeSound.at(mountX, mountY, 1f, chargeSoundVolume);
            w.shotTimer += Time.delta;
            if(w.shotTimer >= w.nextShotTime){
                shootOrb(u, w, mountX, mountY);
                w.nextShotTime += shotInterval;
                w.shotsPrepared--;
                if(w.shotsPrepared <= 0){
                    w.shotsTurnsPrepared--;
                    w.shotsPrepared = w.shotsSet;
                    w.nextShotTime += (pauseDuration - shotInterval);
                }
                if(w.shotsTurnsPrepared <= 0){
                    w.shootingShots = false;
                }
            }else if(w.shotTimer < chargeDuration){
                float prog = Mathf.clamp((chargeDuration - w.shotTimer) / chargeDuration);
                if(!headless) Effect.shake(chargeShake * prog, chargeShake, mountX, mountY);
                w.orbProg = w.chargeProg1 = 1 - prog;
                w.chargeProg2 = 0;
            }
            if(w.shotTimer >= chargeDuration){
                w.orbProg = w.chargeProg1 = 1;
                if(w.shotsPrepared >= w.shotsSet && w.shotTimer <= w.nextShotTime){
                    w.orbProg = 1 - 0.67f * Mathf.clamp((w.nextShotTime - w.shotTimer) / pauseDuration);
                    w.chargeProg2 = 1 - Mathf.clamp((w.nextShotTime - w.shotTimer) / pauseDuration);
                }else if(w.shotsPrepared < w.shotsSet){
                    w.chargeProg2 = 0;
                }
            }
            w.reload = actualReload;
        }
    }

    public void shootOrb(Unit u, MetaWeaponMount w, float mx, float my){
        if(bullet == null) return;
        if(!headless){
            shootSound.at(mx, my, 1f, shootSoundVolume);
            bullet.shootEffect.at(mx, my, w.rotation, bullet.hitColor, u);
            bullet.smokeEffect.at(mx, my, w.rotation, bullet.hitColor, u);
            Effect.shake(shake, shake, mx, my);
        }
        w.bullet = bullet.create(u, u, u.team, mx, my, w.rotation, -1f, (1f - velocityRnd) + Mathf.random(velocityRnd) + extraVelocity, 1f, null, null, w.aimX, w.aimY, w.target);
    }

    public void detect(Unit u, MetaWeaponMount w){
        w.units.clear();
        w.self = u;
        Units.nearby(u.team, u.x, u.y, detectRange, w.consUnit);
        w.level = Math.max(w.units.size * levelRising + defaultLevel, 0);
    }

    public int getShots(Unit u, MetaWeaponMount w){
        float mul = u.reloadMultiplier();
        float l = Math.max(w.level * mul, 0);
        return Math.min(Mathf.floor(l * levelUpShots) + defaultShots, maxShots);
    }

    @Override
    public void draw(Unit u, WeaponMount mount){
        if(!headless && mount instanceof MetaWeaponMount w) {
            float z = Draw.z();
            float
                    mountX = u.x + Angles.trnsx(u.rotation - 90, x, y),
                    mountY = u.y + Angles.trnsy(u.rotation - 90, x, y);

            if(w.shootingShots) {
                Draw.z(Layer.effect);
                float p1 = Mathf.pow(w.orbProg, 0.5f);
                float p2 = Mathf.pow(w.chargeProg1, 0.5f);
                float p3 = 1 - w.chargeProg1 * w.chargeProg1;
                float p4 = 4 * w.chargeProg1 * (1 - w.chargeProg1);
                float p5 = 4 * w.chargeProg2 * (1 - w.chargeProg2);
                float or = p1 * orbSize;
                float rs = w.orbProg * (w.shotTimer >= chargeDuration ? Mathf.clamp((w.nextShotTime - w.shotTimer) / shotInterval) : 1);
                float rx = Mathf.range(rs) * 1.5f;
                float ry = Mathf.range(rs) * 1.5f;
                Fill.circle(mountX + rx, mountY + ry, or);
                Draw.z(Layer.fogOfWar - 0.9f);
                Draw.color(Color.black);
                float max = 10;
                for (int i = 0; i < max; i++) {
                    float r = or * 0.7f + or * 0.15f * (i / max);
                    float a = Mathf.pow(1f - i / max, 1f);
                    Draw.alpha(a);
                    Fill.circle(mountX + rx, mountY + ry, r);
                }

                Draw.z(Layer.bullet - 1f);
                Draw.blend(Blending.additive);
                float endC = color.cpy().a(0).toFloatBits();
                float startC = color.cpy().a(p2).toFloatBits();
                float len = 15f * tilesize * p3;
                for (int i = 0; i < 3; i++) {
                    float a1 = Time.time * 3f + i * 120f;
                    float a2 = a1 + 30f;
                    float endX1 = mountX + len * Mathf.cosDeg(a1);
                    float endY1 = mountY + len * Mathf.sinDeg(a1);
                    float endX2 = mountX + len * Mathf.cosDeg(a2);
                    float endY2 = mountY + len * Mathf.sinDeg(a2);
                    Fill.quad(mountX, mountY, startC, mountX, mountY, startC,
                            endX1, endY1, endC, endX2, endY2, endC);
                }
                Draw.blend();
                Draw.z(Layer.bullet);
                len = 6.5f * tilesize * p4;
                Draw.color(color);
                float stroke = 0.4f * tilesize;
                for (int i = 0; i < 3; i++) {
                    float a = Time.time * -3f + i * 120f;
                    float endX = mountX + len * Mathf.cosDeg(a);
                    float endY = mountY + len * Mathf.sinDeg(a);
                    float sideDx = stroke * Mathf.cosDeg(a + 90f);
                    float sideDy = stroke * Mathf.sinDeg(a + 90f);
                    float sideX1 = mountX + sideDx;
                    float sideY1 = mountY + sideDy;
                    float sideX2 = mountX - sideDx;
                    float sideY2 = mountY - sideDy;
                    Fill.tri(endX, endY, sideX1, sideY1, sideX2, sideY2);
                }

                stroke = 0.3f * tilesize;
                Lines.stroke(stroke);
                Lines.circle(mountX, mountY, p5 * 5f * tilesize);

                Drawf.light(mountX, mountY, w.orbProg * 5f * tilesize, color, 1);
            }

            Draw.z(Layer.bullet);
            float len = 12f;
            Draw.color(color);
            float stroke = 5f;
            float shots = getShots(u, w);
            for (int i = 0; i < shots; i++) {
                float o = i * 360f / shots;
                float a = Time.time * -2f + o;
                float endX = mountX + len * Mathf.cosDeg(a);
                float endY = mountY + len * Mathf.sinDeg(a);
                float sideDx = stroke * Mathf.cosDeg(a + 90f);
                float sideDy = stroke * Mathf.sinDeg(a + 90f);
                float sideX1 = mountX + sideDx;
                float sideY1 = mountY + sideDy;
                float sideX2 = mountX - sideDx;
                float sideY2 = mountY - sideDy;
                Fill.tri(endX, endY, sideX1, sideY1, sideX2, sideY2);
                a = Time.time * 1.5f + o;
                endX = mountX + len * Mathf.cosDeg(a);
                endY = mountY + len * Mathf.sinDeg(a);
                sideDx = stroke * Mathf.cosDeg(a + 90f);
                sideDy = stroke * Mathf.sinDeg(a + 90f);
                sideX1 = mountX + sideDx;
                sideY1 = mountY + sideDy;
                sideX2 = mountX - sideDx;
                sideY2 = mountY - sideDy;
                Fill.tri(endX, endY, sideX1, sideY1, sideX2, sideY2);
            }

            Draw.color();
            Draw.z(z);
        }
    }
}
