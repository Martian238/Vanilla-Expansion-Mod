package VanillaExpansion.expand.type.unit;
import VanillaExpansion.EntityRegister;
import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Angles;
import arc.math.Mathf;
import arc.math.geom.Position;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.Tmp;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.ai.types.CommandAI;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Units;
import mindustry.entities.abilities.Ability;
import mindustry.entities.bullet.*;
import mindustry.entities.units.StatusEntry;
import mindustry.entities.units.UnitController;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.input.InputHandler;
import mindustry.mod.Mods;
import mindustry.type.Item;
import mindustry.type.StatusEffect;
import mindustry.type.UnitType;
import mindustry.world.Tile;
import mindustry.world.blocks.payloads.BuildPayload;
import mindustry.world.blocks.payloads.Payload;
import mindustry.world.blocks.power.PowerGraph;
import mindustry.world.meta.Env;
import static mindustry.Vars.*;
public class HyperUnit extends PayloadUnit {
    private boolean multiMod = false, modFound = false;
    private float statTimer = 0f;

    public static PayloadUnit create() {
        return new HyperUnit();
    }

    private void findOtherModEnemies() {
        multiMod = false;
        for (Unit u : Groups.unit) {
            if (!u.type.name.startsWith("ve-") && !u.type.isVanilla() && u.team != team) {
                multiMod = true;
            }
        }
        for (Building b : Groups.build) {
            if (!b.block.name.startsWith("ve-") && !b.block.isVanilla() && b.team != team) {
                multiMod = true;
            }
        }
    }

    private void findMods() {
        multiMod = false;
        if (!mobile) {
            Seq<Mods.LoadedMod> mods = Vars.mods.getMods();
            Seq<String> multiModList = new Seq<>();
            multiModList.clear();
            if (mods != null) {
                for (Mods.LoadedMod mod : mods) {
                    if (mod.name.equals("ve") || mod.name.equals("vanilla-expansion") || mod.dependencies.contains(m -> m.name.equals("ve")) || mod.softDependencies.contains(m -> m.name.equals("ve"))) {
                        continue;
                    } else if (!mod.meta.hidden && mod.enabled()) {
                        multiMod = true;
                        multiModList.add(mod.name);
                    }
                }
            }
        }
        modFound = true;
    }

    private boolean mobile = false;
    public boolean publicMultiMod = false;
    public boolean tryRecovery = false;

    @Override
    public int classId() {
        return EntityRegister.getID(getClass());
    }

    private boolean switchToEventMode = false;

    @Override
    public void update() {
        if (!switchToEventMode) {
            actualUpdate();
        }
    }

    protected void actualUpdate() {
        if (!modFound) {
            mobile = Vars.mobile;
            try {
                findMods();
            } catch (Exception e) {
                mobile = true;
            }
        }
        if (multiMod) {
            if (dead) {
                dead = false;
                healthSet(maxHealth);
            }
            if (!switchToEventMode) {
                switchToEventMode = true;
                UnitEventUpdateManager.add(this);
            }
        }
        statTimer++;
        if (statTimer >= 5) {
            if (mobile) {
                findOtherModEnemies();
            }
            statTimer = 0f;
        }
        if (switchToEventMode) {
            overrideUpdate();
        } else {
            super.update();
        }
    }

    private void overrideUpdate() {
        if (!net.client() || isLocal()) {
            float px = x;
            float py = y;
            move(vel.x * Time.delta, vel.y * Time.delta);
            if (Mathf.equal(px, x)) vel.x = 0;
            if (Mathf.equal(py, y)) vel.y = 0;
            vel.scl(Math.max(1.0F - drag * Time.delta, 0));
        }
        updateBuildLogic();
        hitTime -= Time.delta / hitDuration;
        stack.amount = Mathf.clamp(stack.amount, 0, itemCapacity());
        itemTime = Mathf.lerpDelta(itemTime, Mathf.num(hasItem()), 0.05F);
        //miner
        if (mineTile != null) {
            Building core = closestCore();
            Item item = getMineResult(mineTile);
            if (core != null && item != null && !acceptsItem(item) && within(core, mineTransferRange) && !offloadImmediately()) {
                int accepted = core.acceptStack(item(), stack().amount, this);
                if (accepted > 0) {
                    Call.transferItemTo(this, item(), accepted, mineTile.worldx() + Mathf.range(tilesize / 2.0F), mineTile.worldy() + Mathf.range(tilesize / 2.0F), core);
                    clearItem();
                }
            }
            if ((!net.client() || isLocal()) && !validMine(mineTile)) {
                mineTile = null;
                mineTimer = 0.0F;
            } else if (mining() && item != null) {
                mineTimer += Time.delta * type.mineSpeed * state.rules.unitMineSpeed(team());
                if (Mathf.chance(0.06 * Time.delta)) {
                    Fx.pulverizeSmall.at(mineTile.worldx() + Mathf.range(tilesize / 2.0F), mineTile.worldy() + Mathf.range(tilesize / 2.0F), 0.0F, item.color);
                }
                if (mineTimer >= 50.0F + (type.mineHardnessScaling ? item.hardness * 15.0F : 15.0F)) {
                    mineTimer = 0;
                    if (state.rules.sector != null && team() == state.rules.defaultTeam)
                        state.rules.sector.info.handleProduction(item, 1);
                    if (core != null && within(core, mineTransferRange) && core.acceptStack(item, 1, this) == 1 && offloadImmediately()) {
                        if (item() == item && !net.client()) addItem(item);
                        Call.transferItemTo(this, item, 1, mineTile.worldx() + Mathf.range(tilesize / 2.0F), mineTile.worldy() + Mathf.range(tilesize / 2.0F), core);
                    } else if (acceptsItem(item)) {
                        InputHandler.transferItemToUnit(item, mineTile.worldx() + Mathf.range(tilesize / 2.0F), mineTile.worldy() + Mathf.range(tilesize / 2.0F), this);
                    } else {
                        mineTile = null;
                        mineTimer = 0.0F;
                    }
                }
                if (!headless) {
                    control.sound.loop(type.mineSound, this, type.mineSoundVolume);
                }
            }
        }
        //payload
        if (payloadPower != null) {
            payloadPower.clear();
        }
        for (Payload pay : payloads) {
            if (pay instanceof BuildPayload pb && pb.build.power != null) {
                if (payloadPower == null) payloadPower = new PowerGraph(false);
                pb.build.power.graph = null;
                payloadPower.add(pb.build);
            }
        }
        if (payloadPower != null) {
            payloadPower.update();
        }
        for (Payload pay : payloads) {
            pay.set(x, y, rotation);
            pay.update(this, null);
        }
        //shield
        shieldAlpha -= Time.delta / 15.0F;
        if (shieldAlpha < 0) shieldAlpha = 0.0F;
        //status
        applied.clear();
        armorOverride = -1.0F;
        speedMultiplier = damageMultiplier = healthMultiplier = reloadMultiplier = buildSpeedMultiplier = dragMultiplier = 1.0F;
        disarmed = false;
        if (!statuses.isEmpty()) {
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
                        if (entry.speedMultiplier >= 1) speedMultiplier *= entry.speedMultiplier;
                        if (entry.healthMultiplier >= 1) healthMultiplier *= entry.healthMultiplier;
                        if (entry.damageMultiplier >= 1) damageMultiplier *= entry.damageMultiplier;
                        if (entry.reloadMultiplier >= 1) reloadMultiplier *= entry.reloadMultiplier;
                        if (entry.buildSpeedMultiplier >= 1) buildSpeedMultiplier *= entry.buildSpeedMultiplier;
                        if (entry.armorOverride >= armor) armorOverride = entry.armorOverride;
                    } else {
                        if (entry.effect.speedMultiplier >= 1) speedMultiplier *= entry.effect.speedMultiplier;
                        if (entry.effect.healthMultiplier >= 1) healthMultiplier *= entry.effect.healthMultiplier;
                        if (entry.effect.damageMultiplier >= 1) damageMultiplier *= entry.effect.damageMultiplier;
                        if (entry.effect.reloadMultiplier >= 1) reloadMultiplier *= entry.effect.reloadMultiplier;
                        if (entry.effect.buildSpeedMultiplier >= 1)
                            buildSpeedMultiplier *= entry.effect.buildSpeedMultiplier;
                    }
                    disarmed = false;
                    entry.effect.update(this, entry);
                }
            }
        }
        //sync
        if ((Vars.net.client() && !isLocal()) || isRemote()) {
            interpolate();
        }
        //unit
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
        }
        Tile tile = tileOn();
        if (wasHealed && healTime <= -1.0F) {
            healTime = 1.0F;
        }
        healTime -= Time.delta / 20.0F;
        wasHealed = false;
        if (!headless) {
            control.sound.loop(type.loopSound, this, type.loopSoundVolume);
            if (type.moveSound != Sounds.none) {
                float progress = Mathf.clamp(vel.len() / type.speed);
                float pitch = Mathf.lerp(type.moveSoundPitchMin, type.moveSoundPitchMax, progress);
                control.sound.loop(type.moveSound, this, type.moveSoundVolume * progress, pitch);
            }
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
        drag = type.drag;
        if (tile != null && tile.build != null) {
            tile.build.unitOnAny(this);
        }
        if (!net.client() && shouldUpdateController()) {
            if (controller.getClass() != CommandAI.class) {
                controller = new CommandAI();
            }
            controller.updateUnit();
        }
        if (!controller.isValidController()) {
            controller = new CommandAI();
        }
    }

    @Override
    public void draw() {
        if (!switchToEventMode) actualDraw();
    }

    public void actualDraw() {
        if (multiMod) {
            if (!Groups.unit.contains(u -> u == this)) {
                Groups.unit.add(this);
            }
            Draw.color(Color.red);
            Lines.stroke(3f);
            Lines.arc(x, y, hitSize, 0.25f, Time.time * 0.2f);
            Lines.arc(x, y, hitSize, 0.25f, Time.time * 0.2f + 120f);
            Lines.arc(x, y, hitSize, 0.25f, Time.time * 0.2f - 120f);
            Draw.color();
        }
        publicMultiMod = multiMod;
        super.draw();
    }

    @Override
    public boolean collides(Hitboxc other) {
        if (multiMod && other instanceof Bullet) {
            return false;
        }
        return super.collides(other);
    }

    @Override
    public boolean killable() {
        return type.killable(this) && !multiMod;
    }

    @Override
    public boolean shouldUpdateController() {
        return true;
    }

    @Override
    public int cap() {
        return multiMod ? Integer.MAX_VALUE : Units.getCap(team);
    }

    @Override
    public void controller(UnitController next) {
        if (multiMod && !tryRecovery) {
            return;
        }
        super.controller(next);
    }

    @Override
    public void set(Position pos) {
        if (multiMod) {
            return;
        }
        super.set(pos);
    }

    @Override
    public void set(float x, float y) {
        if (multiMod) {
            return;
        }
        super.set(x, y);
    }

    @Override
    public void set(UnitType def, UnitController controller) {
        if (multiMod) {
            return;
        }
        super.set(def, controller);
    }

    @Override
    public void setType(UnitType type) {
        if (multiMod) {
            return;
        }
        super.setType(type);
    }

    @Override
    public boolean dead() {
        if (multiMod) {
            if (health <= 0) {
                healthSet(maxHealth);
            }
            return false;
        }
        return super.dead();
    }

    @Override
    public void dead(boolean d) {
        if (multiMod) {
            dead = false;
            healthSet(maxHealth);
            return;
        }
        super.dead(d);
    }

    private void healthSet(float h) {
        health = h;
    }

    @Override
    public void kill() {
        if (multiMod) {
            return;
        }
        super.kill();
    }

    @Override
    public void killed() {
        if (multiMod) {
            return;
        }
        super.killed();
    }

    @Override
    public void destroy() {
        if (multiMod) {
            return;
        }
        super.destroy();
    }

    @Override
    public void remove() {
        if (multiMod) {
            return;
        }
        super.remove();
    }

    @Override
    public boolean isAdded() {
        if (multiMod) return true;
        return super.isAdded();
    }

    @Override
    public void team(Team t) {
        if (t != this.team && multiMod && !isPlayer()) {
            return;
        }
        super.team(t);
    }

    @Override
    public void health(float h) {
        if (multiMod) {
            healthSet(maxHealth);
            return;
        }
        super.health(h);
    }

    @Override
    public void rawDamage(float d) {
        if (multiMod) {
            return;
        }
        super.rawDamage(d);
    }
}
