package VanillaExpansion.expand.world.block.debug.Module;
import VanillaExpansion.expand.world.block.debug.DebugBlock;
import VanillaExpansion.expand.world.block.debug.DebugModule;
import arc.Core;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.scene.ui.Label;
import arc.scene.ui.Slider;
import arc.scene.ui.layout.Table;
import arc.struct.Queue;
import arc.util.Strings;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.entities.Units;
import mindustry.entities.units.BuildPlan;
import mindustry.game.Team;
import mindustry.game.Teams.BlockPlan;
import mindustry.gen.BlockUnitc;
import mindustry.gen.BlockUnitUnit;
import mindustry.gen.Building;
import mindustry.gen.Player;
import mindustry.graphics.Drawf;
import mindustry.type.UnitType;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.ConstructBlock.ConstructBuild;
public class BuildTurretModule implements DebugModule {
    public static final String ID = "build-turret";
    public static final String CONFIG_PREFIX = "buildturret";
    public static final String KEY_RANGE = "range";
    public static final String KEY_BUILD_SPEED = "buildspeed";
    public static final String KEY_BEAM_OFFSET = "beamoffset";
    public static final String KEY_TARGET_INTERVAL = "targetinterval";
    public static final String KEY_ROTATE_SPEED = "rotatespeed";
    public static final String KEY_DRAW_BUILDING = "drawbuilding";
    public static final String NAME_KEY = "debug.module.buildturret.name";
    public static final String NAME_DEFAULT = "建造炮塔 / Build Turret";
    public static final String KEY_RANGE_LABEL = "debug.module.buildturret.range";
    public static final String RANGE_LABEL = "范围 / Range";
    public static final String KEY_BUILD_SPEED_LABEL = "debug.module.buildturret.buildSpeed";
    public static final String BUILD_SPEED_LABEL = "建造速度 / Build Speed";
    public static final String KEY_BEAM_OFFSET_LABEL = "debug.module.buildturret.beamOffset";
    public static final String BEAM_OFFSET_LABEL = "光束偏移 / Beam Offset";
    public static final String KEY_TARGET_INTERVAL_LABEL = "debug.module.buildturret.targetInterval";
    public static final String TARGET_INTERVAL_LABEL = "搜索间隔 / Target Interval";
    public static final String KEY_ROTATE_SPEED_LABEL = "debug.module.buildturret.rotateSpeed";
    public static final String ROTATE_SPEED_LABEL = "旋转速度 / Rotate Speed";
    public static final String KEY_DRAW_BUILDING_LABEL = "debug.module.buildturret.drawBuilding";
    public static final String DRAW_BUILDING_LABEL = "绘制建筑 / Draw Building";
    public static final String KEY_STATUS = "debug.module.buildturret.status";
    public static final String STATUS = "[lightgray]建造：";
    public static final String KEY_PLANS_LABEL = "debug.module.buildturret.plans";
    public static final String PLANS_LABEL = "队列 / Plans";
    public static final Color BASE_COLOR = Color.valueOf("7ad0ff");
    public static final float MIN_RANGE = 1f, MAX_RANGE = 40f;
    public static final float MIN_BUILD_SPEED = 0.1f, MAX_BUILD_SPEED = 20f;
    public static final float MIN_BEAM_OFFSET = 0f, MAX_BEAM_OFFSET = 20f;
    public static final float MIN_TARGET_INTERVAL = 1f, MAX_TARGET_INTERVAL = 120f;
    public static final float MIN_ROTATE_SPEED = 0.1f, MAX_ROTATE_SPEED = 30f;
    public static final float TOGGLE_HEIGHT = 34f;
    //默认可调参数
    public float range = 10f;
    public float buildSpeed = 1f;
    public float buildBeamOffset = 0f;
    public float targetInterval = 15f;
    public float rotateSpeed = 10f;
    public boolean drawBuilding = true;
    //运行时状态
    private static UnitType sharedUnitType;
    private BlockUnitc unit;
    private mindustry.gen.Unit following;
    private BlockPlan lastPlan;
    public float warmup;
    public float efficiency = 1f;
    public boolean suppressed = false;
    public boolean controlled = false;
    private float targetTimer = 0f;
    private float breakTimer = 0f;
    @Override
    public String id() {
        return ID;
    }
    @Override
    public String displayName() {
        return Core.bundle.get(NAME_KEY, NAME_DEFAULT);
    }
    @Override
    public void attach(DebugBlock.DebugBuild build) {
        if (sharedUnitType == null) {
            sharedUnitType = createUnitType();
        }
        syncUnitType();
        unit = (BlockUnitc) sharedUnitType.create(build.team);
        unit.rotation(90f);
        unit.tile(build);
        unit.team(build.team);
        following = null;
        lastPlan = null;
        warmup = 0f;
        targetTimer = 0f;
        breakTimer = 0f;
    }
    @Override
    public void detach(DebugBlock.DebugBuild build) {
        if (unit != null) {
            unit.plans().clear();
            unit = null;
        }
        following = null;
        lastPlan = null;
    }
    @Override
    public void update(DebugBlock.DebugBuild build) {
        if (unit == null) return;
        unit.tile(build);
        unit.team(build.team);
        if (unit.activelyBuilding()) {
            unit.lookAt(angleTo(build, unit.buildPlan()));
        }
        if (suppressed) {
            efficiency = 0f;
        }
        unit.buildSpeedMultiplier(efficiency * Time.delta / 60f);
        unit.speedMultiplier(efficiency * Time.delta / 60f);
        warmup = Mathf.lerpDelta(warmup, unit.activelyBuilding() ? efficiency : 0f, 0.1f);
        if (!controlled) {
            unit.updateBuilding(true);
            if (following != null) {
                if (!following.isValid() || !following.activelyBuilding()) {
                    following = null;
                    unit.plans().clear();
                } else {
                    unit.plans().clear();
                    unit.plans().addFirst(following.buildPlan());
                    lastPlan = null;
                }
            } else if (unit.buildPlan() == null) {
                targetTimer += Time.delta;
                if (targetTimer >= targetInterval) {
                    targetTimer = 0f;
                    searchForPlan(build);
                }
            } else {validatePlan(build);}
        } else {
            following = null;
            lastPlan = null;
        }
        unit.plans().remove(b -> b.build() == build);
        unit.updateBuildLogic();
    }

    @Override
    public void draw(DebugBlock.DebugBuild build) {
        if (!drawBuilding || unit == null) return;
        if (efficiency > 0f) {
            unit.drawBuilding();
        }
    }

    @Override
    public void drawSelect(DebugBlock.DebugBuild build) {
        float rad = range * Vars.tilesize;
        Drawf.dashCircle(build.x, build.y, rad, BASE_COLOR);
        Drawf.text(displayName(), build.x, build.y + rad + 6f, BASE_COLOR, 1f);
    }

    @Override
    public void buildConfig(DebugBlock.DebugBuild build, Table table, Runnable rebuild) {
        table.add(toggleRow(build, rebuild)).growX().padBottom(4f).row();
        addSlider(build, table, label(KEY_RANGE_LABEL, RANGE_LABEL), KEY_RANGE, MIN_RANGE, MAX_RANGE, 0.5f, range, false);
        addSlider(build, table, label(KEY_BUILD_SPEED_LABEL, BUILD_SPEED_LABEL), KEY_BUILD_SPEED, MIN_BUILD_SPEED, MAX_BUILD_SPEED, 0.1f, buildSpeed, false);
        addSlider(build, table, label(KEY_BEAM_OFFSET_LABEL, BEAM_OFFSET_LABEL), KEY_BEAM_OFFSET, MIN_BEAM_OFFSET, MAX_BEAM_OFFSET, 0.5f, buildBeamOffset, false);
        addSlider(build, table, label(KEY_TARGET_INTERVAL_LABEL, TARGET_INTERVAL_LABEL), KEY_TARGET_INTERVAL, MIN_TARGET_INTERVAL, MAX_TARGET_INTERVAL, 1f, targetInterval, true);
        addSlider(build, table, label(KEY_ROTATE_SPEED_LABEL, ROTATE_SPEED_LABEL), KEY_ROTATE_SPEED, MIN_ROTATE_SPEED, MAX_ROTATE_SPEED, 0.5f, rotateSpeed, false);
        table.label(this::status).left().padTop(2f).row();
    }

    @Override
    public boolean configure(DebugBlock.DebugBuild build, Object value) {
        if (!(value instanceof String command)) return false;
        String[] parts = command.split(":");
        if (parts.length != 3 || !parts[0].equals(CONFIG_PREFIX)) return false;

        if (parts[1].equals(KEY_DRAW_BUILDING)) {
            drawBuilding = Boolean.parseBoolean(parts[2]);
            return true;
        }

        float amount;
        try {
            amount = Float.parseFloat(parts[2]);
        } catch (NumberFormatException e) {
            return false;
        }
        switch (parts[1]) {
            case KEY_RANGE -> range = Mathf.clamp(amount, MIN_RANGE, MAX_RANGE);
            case KEY_BUILD_SPEED -> buildSpeed = Mathf.clamp(amount, MIN_BUILD_SPEED, MAX_BUILD_SPEED);
            case KEY_BEAM_OFFSET -> buildBeamOffset = Mathf.clamp(amount, MIN_BEAM_OFFSET, MAX_BEAM_OFFSET);
            case KEY_TARGET_INTERVAL -> targetInterval = Mathf.clamp(amount, MIN_TARGET_INTERVAL, MAX_TARGET_INTERVAL);
            case KEY_ROTATE_SPEED -> rotateSpeed = Mathf.clamp(amount, MIN_ROTATE_SPEED, MAX_ROTATE_SPEED);
            default -> {
                return false;
            }
        }
        syncUnitType();
        return true;
    }

    @Override
    public void write(DebugBlock.DebugBuild build, Writes write) {
        write.f(range);
        write.f(buildSpeed);
        write.f(buildBeamOffset);
        write.f(targetInterval);
        write.f(rotateSpeed);
        write.bool(drawBuilding);
        write.f(warmup);
    }

    @Override
    public void read(DebugBlock.DebugBuild build, Reads read, byte revision) {
        range = Mathf.clamp(read.f(), MIN_RANGE, MAX_RANGE);
        buildSpeed = Mathf.clamp(read.f(), MIN_BUILD_SPEED, MAX_BUILD_SPEED);
        buildBeamOffset = Mathf.clamp(read.f(), MIN_BEAM_OFFSET, MAX_BEAM_OFFSET);
        targetInterval = Mathf.clamp(read.f(), MIN_TARGET_INTERVAL, MAX_TARGET_INTERVAL);
        rotateSpeed = Mathf.clamp(read.f(), MIN_ROTATE_SPEED, MAX_ROTATE_SPEED);
        drawBuilding = read.bool();
        warmup = read.f();
        syncUnitType();
    }

    private float angleTo(DebugBlock.DebugBuild build, BuildPlan plan) {
        return Mathf.atan2(plan.x * Vars.tilesize - build.x, plan.y * Vars.tilesize - build.y) * Mathf.radDeg;
    }

    private void searchForPlan(DebugBlock.DebugBuild build) {
        Team team = build.team;
        float worldRange = range * Vars.tilesize;
        Queue<BlockPlan> blocks = team.data().plans;
        for (int i = 0; i < blocks.size; i++) {
            BlockPlan block = blocks.get(i);
            if (within(build, block.x * Vars.tilesize, block.y * Vars.tilesize, worldRange)) {
                var btype = block.block;
                boolean infinite = Vars.state.rules.infiniteResources
                        || team.rules().infiniteResources
                        || team.items().has(btype.requirements, Vars.state.rules.buildCostMultiplier);
                if (canPlace(btype, team, block.x, block.y, block.rotation) && infinite) {
                    unit.addBuild(new BuildPlan(
                            block.x, block.y, block.rotation, block.block, block.config));
                    blocks.addLast(blocks.removeIndex(i));
                    lastPlan = block;
                    return;
                }
            }
        }

        if (unit.buildPlan() == null) {
            following = null;
            Units.nearby(team, build.x, build.y, worldRange, u -> {
                if (following != null) return;
                if (u.canBuild() && u.activelyBuilding()) {
                    BuildPlan plan = u.buildPlan();
                    Building b = Vars.world.build(plan.x, plan.y);
                    if (b instanceof ConstructBuild && within(build, b.x, b.y, worldRange)) {
                        following = u;
                    }
                }
            });
        }
    }

    private void validatePlan(DebugBlock.DebugBuild build) {
        BuildPlan req = unit.buildPlan();
        if (req == null) return;

        if (!req.breaking) {
            breakTimer += Time.delta;
            if (breakTimer >= 30f) {
                breakTimer = 0f;
                for (Player player : build.team.data().players) {
                    if (player.isBuilder() && player.unit().activelyBuilding()
                            && player.unit().buildPlan().samePos(req)
                            && player.unit().buildPlan().breaking) {
                        unit.plans().removeFirst();
                        build.team.data().plans.remove(p -> p.x == req.x && p.y == req.y);
                        return;
                    }
                }
            }
        }

        boolean valid =
                !(lastPlan != null && lastPlan.removed) &&
                        ((req.tile() != null && req.tile().build instanceof ConstructBuild cons && cons.current == req.block)
                                || (req.breaking
                                ? canBreak(req.x, req.y)
                                : canPlace(req.block, build.team, req.x, req.y, req.rotation)));

        if (!valid) {
            unit.plans().removeFirst();
            lastPlan = null;
        }
    }
    private boolean canPlace(Block type, Team team, int x, int y, int rotation) {
        Tile tile = Vars.world.tile(x, y);
        if (tile == null) return false;
        Block current = tile.block();
        if (!current.isAir()) return false;
        if (!type.canPlaceOn(tile, team, rotation)) return false;
        if (!type.canReplace(current)) return false;
        if (overlaps(type, x, y)) return false;
        return !unitsOverlap(type, x, y);
    }
    private boolean canBreak(int x, int y) {
        Tile tile = Vars.world.tile(x, y);
        if (tile == null) return false;
        Block current = tile.block();
        return !current.isAir();
    }
    private boolean overlaps(Block type, int x, int y) {
        int size = type.size;
        int tx = x - (size - 1) / 2;
        int ty = y - (size - 1) / 2;
        for (int i = 0; i < size; i++) {
            for (int j = 0; j < size; j++) {
                Tile t = Vars.world.tile(tx + i, ty + j);
                if (t == null) return true;
                Block b = t.block();
                if (!b.isAir()) return true;
            }
        }
        return false;
    }
    private boolean unitsOverlap(Block type, int x, int y) {
        float wx = x * Vars.tilesize + type.offset;
        float wy = y * Vars.tilesize + type.offset;
        float half = type.size * Vars.tilesize / 2f;
        final boolean[] overlap = {false};
        Units.nearby(wx - half, wy - half, half * 2f, half * 2f, u -> {
            if (overlap[0]) return;
            if (u.hitSize > 0f) {
                overlap[0] = true;
            }
        });
        return overlap[0];
    }
    private boolean within(DebugBlock.DebugBuild build, float wx, float wy, float wrange) {
        return Mathf.within(build.x, build.y, wx, wy, wrange);
    }

    private UnitType createUnitType() {
        return new UnitType("debug-buildturret-unit") {{
            hidden = true;
            internal = true;
            speed = 0f;
            hitSize = 0f;
            health = 1;
            itemCapacity = 0;
            rotateSpeed = BuildTurretModule.this.rotateSpeed;
            buildBeamOffset = BuildTurretModule.this.buildBeamOffset;
            buildRange = BuildTurretModule.this.range;
            buildSpeed = BuildTurretModule.this.buildSpeed;
            constructor = BlockUnitUnit::create;
        }};
    }

    private void syncUnitType() {
        if (sharedUnitType == null) return;
        sharedUnitType.rotateSpeed = rotateSpeed;
        sharedUnitType.buildBeamOffset = buildBeamOffset;
        sharedUnitType.buildRange = range;
        sharedUnitType.buildSpeed = buildSpeed;
    }

    private String status() {
        int plans = unit == null ? 0 : unit.plans().size;
        String state = unit != null && unit.activelyBuilding() ? "[green]建造中[]" : "[lightgray]空闲[]";
        return Core.bundle.get(KEY_STATUS, STATUS) + state
                + " / [accent]" + plans + "[] " + Core.bundle.get(KEY_PLANS_LABEL, PLANS_LABEL);
    }

    private Table toggleRow(DebugBlock.DebugBuild build, Runnable rebuild) {
        Table row = new Table();
        row.left();
        row.defaults().growX().height(TOGGLE_HEIGHT).pad(2f);
        row.button(label(KEY_DRAW_BUILDING_LABEL, DRAW_BUILDING_LABEL), Styles.flatTogglet,
                        () -> setDrawBuilding(build, !drawBuilding, rebuild))
                .checked(b -> drawBuilding);
        return row;
    }

    private void setDrawBuilding(DebugBlock.DebugBuild build, boolean value, Runnable rebuild) {
        if (drawBuilding == value) return;
        drawBuilding = value;
        build.configure(CONFIG_PREFIX + ":" + KEY_DRAW_BUILDING + ":" + value);
        if (rebuild != null) rebuild.run();
    }

    private void addSlider(DebugBlock.DebugBuild build, Table table, String label, String key,
                           float min, float max, float step, float value, boolean integer) {
        Table row = new Table();
        row.left();
        row.add(label).left().growX().color(Color.lightGray);

        Slider slider = new Slider(min, max, step, false);
        slider.setValue(value);
        Label amount = new Label(format(slider.getValue(), integer));

        slider.changed(() -> {
            amount.setText(format(slider.getValue(), integer));
            applyValue(build, key, slider.getValue(), integer);
        });

        row.add(slider).growX().padLeft(6f).padRight(6f);
        row.add(amount).right().width(70f);
        table.add(row).growX().pad(2f).row();
    }

    private void applyValue(DebugBlock.DebugBuild build, String key, float value, boolean integer) {
        switch (key) {
            case KEY_RANGE -> range = Mathf.clamp(value, MIN_RANGE, MAX_RANGE);
            case KEY_BUILD_SPEED -> buildSpeed = Mathf.clamp(value, MIN_BUILD_SPEED, MAX_BUILD_SPEED);
            case KEY_BEAM_OFFSET -> buildBeamOffset = Mathf.clamp(value, MIN_BEAM_OFFSET, MAX_BEAM_OFFSET);
            case KEY_TARGET_INTERVAL -> targetInterval = Mathf.clamp(value, MIN_TARGET_INTERVAL, MAX_TARGET_INTERVAL);
            case KEY_ROTATE_SPEED -> rotateSpeed = Mathf.clamp(value, MIN_ROTATE_SPEED, MAX_ROTATE_SPEED);
        }
        syncUnitType();
        build.configure(CONFIG_PREFIX + ":" + key + ":" + (integer ? Integer.toString((int) value) : Float.toString(value)));
    }

    private String format(float value, boolean integer) {
        return integer ? Integer.toString((int) value) : Strings.fixed(value, 2);
    }

    private String label(String key, String fallback) {
        return Core.bundle.get(key, fallback);
    }
}