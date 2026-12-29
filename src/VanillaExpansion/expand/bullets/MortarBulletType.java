package VanillaExpansion.expand.bullets;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.math.Mathf;
import arc.util.Nullable;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.ai.types.MissileAI;
import mindustry.entities.Mover;
import mindustry.entities.Units;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.entities.part.DrawPart;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Trail;
import mindustry.world.blocks.ControlBlock;

import static mindustry.Vars.*;

public class MortarBulletType extends BasicBulletType {
    public MortarBulletType() {
        shrinkX = shrinkY = 0;
        hittable = reflectable = absorbable = false;
        trailLength = 10;
        lightRadius = 10f * tilesize;
        lightOpacity = 1f;
        collides = false;
        scaleLife = true;
    }

    public float maxHeight = 60f * tilesize;
    public float heightRand = 5f * tilesize;
    public float stereoScale = 32f / 21f;//迫击炮炮口的椭圆长短轴长度之比
    public boolean useSpeedShrink = true;
    public float speedShrink = 0.5f;//根据高度缩短的比例
    public float staticShootX = 0, staticShootY = 0;
    public boolean useStaticOffsetSpeed = true;
    public boolean lifetimeStaySame = true;//发射时保证存在时间不变，只改变速度来调整落点

    public float staticOffsetRot(float ox, float oy, float or, float speed, float life){
        if(speed == 0) return or;
        float tx = ox + speed * life * Mathf.cosDeg(or);
        float ty = oy + speed * life * Mathf.sinDeg(or);
        float nx = ox + staticShootX;
        float ny = oy + staticShootY;
        if(tx == nx && ty == ny) return or;
        return Mathf.atan2(tx - nx, ty - ny) * Mathf.radiansToDegrees;
    }
    public float staticOffsetSpeed(float ox, float oy, float or, float speed, float life){
        if(speed == 0 || life == 0) return speed;
        float dst = speed * life;
        float tx = ox + dst * Mathf.cosDeg(or);
        float ty = oy + dst * Mathf.sinDeg(or);
        float nx = ox + staticShootX;
        float ny = oy + staticShootY;
        float dstNew = Mathf.dst(tx, ty, nx, ny);
        return (dstNew / dst) * speed;
    }

    @Override
    public @Nullable Bullet create(
            @Nullable Entityc owner, @Nullable Entityc shooter, Team team, float x, float y, float angle, float damage, float velocityScl,
            float lifetimeScl, Object data, @Nullable Mover mover, float aimX, float aimY, @Nullable Teamc target
    ){
        angle += angleOffset + Mathf.range(randomAngleOffset);

        if(!Mathf.chance(createChance)) return null;
        if(ignoreSpawnAngle) angle = 0;
        if(spawnUnit != null){
            //don't spawn units clientside!
            if(!net.client()){
                Unit spawned = spawnUnit.create(team);
                spawned.set(x + staticShootX, y + staticShootY);
                spawned.rotation = staticOffsetRot(x, y, angle, speed * velocityScl, lifetime * lifetimeScl);
                //immediately spawn at top speed, since it was launched
                if(spawnUnit.missileAccelTime <= 0f){
                    spawned.vel.trns(staticOffsetRot(x, y, angle, speed * velocityScl, lifetime * lifetimeScl),
                            spawnUnit.speed);
                }
                //assign unit owner
                if(spawned.controller() instanceof MissileAI ai){
                    if(shooter instanceof Unit unit){
                        ai.shooter = unit;
                    }

                    if(shooter instanceof ControlBlock control){
                        ai.shooter = control.unit();
                    }

                }
                spawned.add();
                Units.notifyUnitSpawn(spawned);
            }
            //Since bullet init is never called, handle killing shooter here
            if(killShooter && owner instanceof Healthc h && !h.dead()) h.kill();

            //no bullet returned
            return null;
        }

        Bullet bullet = Bullet.create();
        bullet.type = this;
        bullet.owner = owner;
        bullet.shooter = (shooter == null ? owner : shooter);
        bullet.team = team;
        bullet.time = 0f;
        bullet.originX = x + staticShootX;
        bullet.originY = y + staticShootY;
        if(!(aimX == -1f && aimY == -1f)){
            bullet.aimTile = target instanceof Building b ? b.tile : world.tileWorld(aimX, aimY);
        }
        bullet.aimX = aimX;
        bullet.aimY = aimY;

        bullet.initVel(staticOffsetRot(x, y, angle, speed * velocityScl, lifetime * lifetimeScl),
                (useStaticOffsetSpeed ? staticOffsetSpeed(x, y, angle, speed * velocityScl, lifetime * (lifetimeStaySame ? 1 : lifetimeScl)) : speed * velocityScl)
                        * (velocityScaleRandMin != 1f || velocityScaleRandMax != 1f ? Mathf.random(velocityScaleRandMin, velocityScaleRandMax) : 1f)
                        * (lifetimeStaySame ? lifetimeScl : 1));
        bullet.set(x + staticShootX, y + staticShootY);
        bullet.lastX = x + staticShootX;
        bullet.lastY = y + staticShootY;
        bullet.lifetime = lifetime * (lifetimeStaySame ? 1 : lifetimeScl) * (lifeScaleRandMin != 1f || lifeScaleRandMax != 1f ? Mathf.random(lifeScaleRandMin, lifeScaleRandMax) : 1f);
        bullet.data = data;
        bullet.hitSize = hitSize;
        bullet.mover = mover;
        bullet.damage = (damage < 0 ? this.damage : damage) * bullet.damageMultiplier();
        bullet.buildingDamageMultiplier = buildingDamageMultiplier;
        //reset trail
        if(bullet.trail != null){
            bullet.trail.clear();
        }
        bullet.add();

        if(keepVelocity && owner instanceof Velc v){
            float len = bullet.vel.len();
            bullet.vel.add(v.vel());

            if(scaleKeepVelocity){
                float newLen = bullet.vel.len();
                //only reduce lifetime, never add
                if(newLen > 0f) bullet.lifetime *= Math.min(1f, len / newLen);
            }
        }
        return bullet;
    }

    @Override
    public void init(){
        super.init();
        drawSize = Math.max(drawSize, maxHeight * 2f + heightRand);
    }

    @Override
    public void update(Bullet b){
        super.update(b);
    }
    @Override
    public void updateTrail(Bullet b){
        if(!headless && trailLength > 0){
            if(b.trail == null){
                b.trail = new Trail(trailLength);
            }
            b.trail.length = trailLength;
            b.trail.update(b.x, b.y + visualHeight(b), trailInterp.apply(b.fin()) * (1f + (trailSinMag > 0 ? Mathf.absin(Time.time, trailSinScl, trailSinMag) : 0f)));
        }
    }
    @Override
    public void draw(Bullet b){
        drawTrail(b);
        drawLight(b);

        float shrink = shrinkInterp.apply(b.fout()) * (useSpeedShrink ? 1 - speedShrink * (1 - Math.abs(b.fin() * 2 - 1)) : 1);
        float height = this.height * ((1f - shrinkY) + shrinkY * shrink);
        float width = this.width * ((1f - shrinkX) + shrinkX * shrink);
        float offset = -90 + (spin != 0 ? Mathf.randomSeed(b.id, 360f) + b.time * spin : 0f) + rotationOffset;

        Color mix = Tmp.c1.set(mixColorFrom).lerp(mixColorTo, b.fin());

        Draw.mixcol(mix, mix.a);

        if(backRegion.found()){
            Draw.color(backColor);
            Draw.rect(backRegion, b.x, b.y + visualHeight(b), width, height, visualRot(b) + offset);
        }

        Draw.color(frontColor);
        Draw.rect(frontRegion, b.x, b.y + visualHeight(b), width, height, visualRot(b) + offset);

        Draw.reset();
    }
    @Override
    public void drawTrail(Bullet b){
        if(trailLength > 0 && b.trail != null){
            //draw below bullets
            float z = Draw.z();
            Draw.z(z - 0.0001f);
            b.trail.draw(trailColor, trailWidth);
            Draw.z(z);
        }
    }
    @Override
    public void drawParts(Bullet b){
        if(parts.size > 0){
            DrawPart.params.set(b.fin(), 0f, 0f, 0f, 0f, 0f, b.x, b.y + visualHeight(b), visualRot(b));
            DrawPart.params.life = b.fin();

            for(int i = 0; i < parts.size; i++){
                parts.get(i).draw(DrawPart.params);
            }
        }
    }
    @Override
    public void drawLight(Bullet b){
        if(lightOpacity <= 0f || lightRadius <= 0f) return;
        Drawf.light(b, lightRadius, lightColor, lightOpacity * Mathf.clamp((lightRadius - height(b)) / lightRadius));
    }
    public float height(Bullet b){
        return (maxHeight + Mathf.randomSeedRange(b.id, heightRand)) * (4 * b.fin() * b.fout());
    }
    public float visualHeight(Bullet b){
        return height(b) * Mathf.cos((float) Math.asin(1 / stereoScale));
    }
    public float topLen(float rot){
        return Mathf.dst(stereoScale * Mathf.cosDeg(rot), Mathf.sinDeg(rot));
    }
    public float sideLen(Bullet b){
        return stereoScale * k(b) * Mathf.cos((float) Math.asin(1 / stereoScale));
    }
    public float visualRotLower(Bullet b){
        float v = sideLen(b) + topLen(b.rotation()) * Mathf.sinDeg(b.rotation());
        float h = topLen(b.rotation()) * Mathf.cosDeg(b.rotation());
        return Mathf.atan2(h, v);
    }
    public float visualRot(Bullet b){
        return visualRotLower(b) * Mathf.radiansToDegrees;
    }
    public float k(Bullet b){
        return (4 - 8 * b.fin()) * (maxHeight + Mathf.randomSeed(b.id, heightRand)) / Math.max(groundDst(b), 0.01f);
    }
    public float groundDst(Bullet b){
        return (b.vel().len() * b.lifetime()) * (stereoScale / topLen(b.rotation()));
    }
}
