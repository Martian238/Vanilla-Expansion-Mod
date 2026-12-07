package VanillaExpansion.expand.type.unit;

import VanillaExpansion.EntityRegister;
import arc.func.Boolf;
import arc.func.Cons;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.content.UnitTypes;
import mindustry.entities.UnitSorts;
import mindustry.entities.Units;
import mindustry.entities.abilities.Ability;
import mindustry.entities.units.StatusEntry;
import mindustry.entities.units.WeaponMount;
import mindustry.gen.*;
import mindustry.graphics.Layer;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import mindustry.world.blocks.environment.Floor;

import static mindustry.Vars.*;

public class AccelMissileUnit extends UnitEntity {


    public float vx = 0, vy = 0, ax = 0, ay = 0;
    public float tx = 0, ty = 0;
    public boolean initialized = false;
    public float speedMul = 1;
    public float killTimer = 0;
    public float spawnX, spawnY;

    public float delta(){ return Time.delta; }

    private Seq<UnitType> types = new Seq<>();

    @Override
    public void update(){
        vel: {
        }
        health: {
            hitTime -= Time.delta / hitDuration;
        }
        items: {
            stack.amount = Mathf.clamp(stack.amount, 0, itemCapacity());
            itemTime = Mathf.lerpDelta(itemTime, Mathf.num(hasItem()), 0.05F);
        }shield: {
            shieldAlpha -= Time.delta / 15.0F;
            if (shieldAlpha < 0) shieldAlpha = 0.0F;
        }
        status: {
            Floor floor = floorOn();
            if (isGrounded() && !type.hovering) {
                apply(floor.status, floor.statusDuration);
            }
            applied.clear();
            armorOverride = -1.0F;
            speedMultiplier = damageMultiplier = healthMultiplier = reloadMultiplier = buildSpeedMultiplier = dragMultiplier = 1.0F;
            disarmed = false;
            if (statuses.isEmpty()) break status;
            int index = 0;
            while (index < statuses.size) {
                StatusEntry entry = statuses.get(index++);
                entry.time = Math.max(entry.time - Time.delta, 0);
                if (entry.effect == null || (entry.time <= 0 && !entry.effect.permanent)) {
                    if (entry.effect != null) {
                        entry.effect.onRemoved(this);
                    }
                    Pools.free(entry);
                    index--;
                    statuses.remove(index);
                } else {
                    applied.set(entry.effect.id);
                    if (entry.effect.dynamic) {
                        speedMultiplier *= entry.speedMultiplier;
                        healthMultiplier *= entry.healthMultiplier;
                        damageMultiplier *= entry.damageMultiplier;
                        reloadMultiplier *= entry.reloadMultiplier;
                        buildSpeedMultiplier *= entry.buildSpeedMultiplier;
                        dragMultiplier *= entry.dragMultiplier;
                        if (entry.armorOverride >= 0.0F) armorOverride = entry.armorOverride;
                    } else {
                        speedMultiplier *= entry.effect.speedMultiplier;
                        healthMultiplier *= entry.effect.healthMultiplier;
                        damageMultiplier *= entry.effect.damageMultiplier;
                        reloadMultiplier *= entry.effect.reloadMultiplier;
                        buildSpeedMultiplier *= entry.effect.buildSpeedMultiplier;
                        dragMultiplier *= entry.effect.dragMultiplier;
                    }
                    disarmed |= entry.effect.disarm;
                    entry.effect.update(this, entry);
                }
            }
        }
        sync: {
            if ((Vars.net.client() && !isLocal()) || isRemote()) {
                interpolate();
            }
        }
        unit: {
            type.update(this);
            if (type.bounded) {
                float bot = 0.0F;
                float left = 0.0F;
                float top = world.unitHeight();
                float right = world.unitWidth();
                if (state.rules.limitMapArea && !team.isAI()) {
                    bot = state.rules.limitY * tilesize;
                    left = state.rules.limitX * tilesize;
                    top = state.rules.limitHeight * tilesize + bot;
                    right = state.rules.limitWidth * tilesize + left;
                }
                if (!net.client() || isLocal()) {
                    float dx = 0.0F;
                    float dy = 0.0F;
                    if (x < left) dx += (-(x - left) / warpDst);
                    if (y < bot) dy += (-(y - bot) / warpDst);
                    if (x > right - tilesize) dx -= (x - (right - tilesize)) / warpDst;
                    if (y > top - tilesize) dy -= (y - (top - tilesize)) / warpDst;
                    velAddNet(dx * Time.delta, dy * Time.delta);
                    float margin = tilesize * 1.0F;
                    x = Mathf.clamp(x, left - margin, right - tilesize + margin);
                    y = Mathf.clamp(y, bot - margin, top - tilesize + margin);
                }
                if (isGrounded()) {
                    x = Mathf.clamp(x, left, right - tilesize);
                    y = Mathf.clamp(y, bot, top - tilesize);
                }
                if (x < -finalWorldBounds + left || y < -finalWorldBounds + bot || x >= right + finalWorldBounds || y >= top + finalWorldBounds) {
                    kill();
                }
            }
            if (Float.isNaN(health)) {
                health = 0.0F;
                kill();
            }
            Floor floor = floorOn();
            Tile tile = tileOn();
            if (isFlying() != wasFlying) {
                if (wasFlying) {
                    if (tile != null) {
                        Fx.unitLand.at(x, y, floor.isLiquid ? 1.0F : 0.5F, tile.getFloorColor());
                    }
                }
                wasFlying = isFlying();
            }
            if (!type.hovering && isGrounded() && type.emitWalkEffect) {
                if ((splashTimer += Mathf.dst(deltaX(), deltaY())) >= (7.0F + hitSize() / 8.0F)) {
                    floor.walkEffect.at(x, y, hitSize() / 8.0F, tile != null ? tile.getFloorColor() : floor.mapColor);
                    splashTimer = 0.0F;
                    if (type.emitWalkSound) {
                        floor.walkSound.at(x, y, Mathf.random(floor.walkSoundPitchMin, floor.walkSoundPitchMax), floor.walkSoundVolume);
                    }
                }
            }
            updateDrowning();
            if (wasHealed && healTime <= -1.0F) {
                healTime = 1.0F;
            }
            healTime -= Time.delta / 20.0F;
            wasHealed = false;
            if (team.isOnlyAI() && state.isCampaign() && state.getSector().isCaptured()) {
                kill();
            }
            if (!headless) {
                control.sound.loop(type.loopSound, this, type.loopSoundVolume);
                if (type.moveSound != Sounds.none) {
                    float progress = Mathf.clamp(vel.len() / type.speed);
                    float pitch = Mathf.lerp(type.moveSoundPitchMin, type.moveSoundPitchMax, progress);
                    control.sound.loop(type.moveSound, this, type.moveSoundVolume * progress, pitch);
                }
            }
            if (!type.supportsEnv(state.rules.env) && !dead) {
                Call.unitEnvDeath(this);
                team.data().updateCount(type, -1);
            }
            for (Ability a : abilities) {
                a.update(this);
            }
            if (trail != null) {
                trail.length = type.trailLength;
                float scale = type.useEngineElevation ? elevation : 1.0F;
                float offset = type.engineOffset / 2.0F + type.engineOffset / 2.0F * scale;
                float cx = x + Angles.trnsx(rotation + 180, offset);
                float cy = y + Angles.trnsy(rotation + 180, offset);
                trail.update(cx, cy);
            }
            drag = type.drag * (isGrounded() ? (floorOn().dragMultiplier) : 1.0F) * dragMultiplier * state.rules.dragMultiplier;
            if (team != state.rules.waveTeam && state.hasSpawns() && (!net.client() || isLocal()) && hittable()) {
                float relativeSize = state.rules.dropZoneRadius + hitSize / 2.0F + 1.0F;
                for (Tile spawn : spawner.getSpawns()) {
                    if (within(spawn.worldx(), spawn.worldy(), relativeSize)) {
                        velAddNet(Tmp.v1.set(this).sub(spawn.worldx(), spawn.worldy()).setLength(0.1F + 1.0F - dst(spawn) / relativeSize).scl(0.45F * Time.delta));
                    }
                }
            }
            if (dead || health <= 0) {
                drag = 0.01F;
                if (Mathf.chanceDelta(0.1)) {
                    Tmp.v1.rnd(Mathf.range(hitSize));
                    type.fallEffect.at(x + Tmp.v1.x, y + Tmp.v1.y);
                }
                if (Mathf.chanceDelta(0.2)) {
                    float offset = type.engineOffset / 2.0F + type.engineOffset / 2.0F * elevation;
                    float range = Mathf.range(type.engineSize);
                    type.fallEngineEffect.at(x + Angles.trnsx(rotation + 180, offset) + Mathf.range(range), y + Angles.trnsy(rotation + 180, offset) + Mathf.range(range), Mathf.random());
                }
                elevation -= type.fallSpeed * Time.delta;
                if (isGrounded() || health <= -maxHealth * type.wreckHealthMultiplier) {
                    Call.unitDestroy(id);
                }
            }
            if (tile != null && tile.build != null) {
                tile.build.unitOnAny(this);
            }
            if (tile != null && isGrounded() && !type.hovering) {
                if (tile.build != null) {
                    tile.build.unitOn(this);
                }
                if (floor.damageTaken > 0.0F) {
                    damageContinuous(floor.damageTaken);
                }
            }
            if (tile != null && !canPassOn()) {
                if (type.canBoost) {
                    elevation = 1.0F;
                } else if (!net.client() && !(!headless && isRemote())) {
                    kill();
                }
            }
            if (!net.client() && !dead && shouldUpdateController()) {
                controller.updateUnit();
            }
            if (!controller.isValidController()) {
                resetController();
            }
            if (spawnedByCore && !isPlayer() && !dead) {
                Call.unitDespawn(this);
            }
        }
        weapons: {
            for (WeaponMount mount : mounts) {
                mount.weapon.update(this, mount);
            }
        }

        if(!initialized){
            targetX = tx = spawnX = x;
            targetY = ty = spawnY = y;
            vx = type.speed * Mathf.cosDeg(rotation);
            vy = type.speed * Mathf.sinDeg(rotation);
            types.clear();
            for(UnitType ut : content.units()){
                if(ut instanceof AccelMissileUnitType && !types.contains(ut)){
                    types.add(ut);
                }
            }
            initialized = true;
        }
        searchEnemies();
        if(hasTarget && Mathf.dst2(targetX, targetY, x, y) <= type.buildRange * type.buildRange) {
            tx = targetX;
            ty = targetY;
            float distanceToSpawn = Mathf.dst(targetX, targetY, spawnX, spawnY);
            if (distanceToSpawn > type.buildRange) {
                tx = spawnX + type.buildRange * (targetX - spawnX) / distanceToSpawn;
                ty = spawnY + type.buildRange * (targetY - spawnY) / distanceToSpawn;
            }
        }
        speedMul = hasTarget ? 1f : type.strafePenalty;
        float td = Mathf.atan2(tx - x, ty - y) * Mathf.radiansToDegrees;
        if(Angles.angleDist(rotation, td) <= type.rotateSpeed * Time.delta){
            rotation = td;
        }else if(Mathf.sinDeg(rotation - td) > 0){
            rotation -= type.rotateSpeed * Time.delta;
        }else{
            rotation += type.rotateSpeed * Time.delta;
        }
        ax = type.accel * Mathf.cosDeg(rotation);
        ay = type.accel * Mathf.sinDeg(rotation);
        vx += ax * delta();
        vy += ay * delta();
        x += vx * delta();
        y += vy * delta();
        vx *= (1 - type.drag * delta());
        vy *= (1 - type.drag * delta());
        killTimer += delta();
        if(killTimer >= type.lifetime) kill();
        if (killTimer >= 60f && !hasTarget && Mathf.chanceDelta(0.1)) {
            int amount = 0;
            for(UnitType ut : types){
                amount += team.data().countType(ut);
                if(amount > state.teams.get(team).unitCap){
                    kill();
                    break;
                }
            }
        }
    }

    public void searchEnemies(){
        Teamc target = Units.bestTarget(team, x, y, type.buildRange, bu, bb, UnitSorts.grouped);
        hasTarget = target != null;
        if(target == null) return;
        targetX = target.x();
        targetY = target.y();
    }

    public float targetX, targetY;
    public boolean hasTarget;

    public Boolf<Unit> bu = u -> u.isAdded() && !u.dead() && u.targetable(team);
    public Boolf<Building> bb = b -> b.block.targetable;



    @Override
    public boolean shouldUpdateController(){
        return false;
    }

    @Override
    public void draw(){
        super.draw();
        /*
        if(headless || team != player.team() || !ui.hudfrag.shown()) return;
        Lines.stroke(1f);
        float cx = tx;
        float cy = ty;
        float r = tilesize * 0.75f;
        float l = r * 0.3f;
        Draw.z(Layer.bullet);
        Draw.color(team.color);
        Lines.lineAngle(cx - r, cy, 45, l);
        Lines.lineAngle(cx - r, cy, -45, l);
        Lines.lineAngle(cx + r, cy, 135, l);
        Lines.lineAngle(cx + r, cy, -135, l);
        Lines.lineAngle(cx, cy - r, 45, l);
        Lines.lineAngle(cx, cy - r, 135, l);
        Lines.lineAngle(cx, cy + r, -45, l);
        Lines.lineAngle(cx, cy + r, -135, l);
        float angle = Mathf.atan2(x - cx, y - cy) * Mathf.radiansToDegrees;
        float d = Mathf.dst(x, y, cx, cy) - tilesize * 1.5f - r * 2;
        Lines.lineAngle(cx + Mathf.cosDeg(angle) * r * 2, cy + Mathf.sinDeg(angle) * r * 2, angle, d);
        Draw.color();
        */
    }

    @Override
    public void write(Writes write){
        super.write(write);
        writeAccelMissile(write);
    }
    @Override
    public void read(Reads read){
        super.read(read);
        readAccelMissile(read);
    }

    public void writeAccelMissile(Writes write) {
        write.f(vx);
        write.f(vy);
        write.f(tx);
        write.f(ty);
        write.bool(initialized);
        write.f(killTimer);
        write.f(spawnX);
        write.f(spawnY);
    }

    public void readAccelMissile(Reads read) {
        vx = read.f();
        vy = read.f();
        tx = targetX = read.f();
        ty = targetY = read.f();
        initialized = read.bool();
        killTimer = read.f();
        spawnX = read.f();
        spawnY = read.f();
    }

    @Override
    public int classId() {
        return EntityRegister.getID(getClass());
    }
}
