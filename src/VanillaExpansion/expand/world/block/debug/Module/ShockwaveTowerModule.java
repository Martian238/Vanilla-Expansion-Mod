package VanillaExpansion.expand.world.block.debug.Module;
import VanillaExpansion.expand.world.block.debug.DebugBlock;
import VanillaExpansion.expand.world.block.debug.DebugModule;
import arc.Core;
import arc.Events;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import arc.scene.ui.Label;
import arc.scene.ui.Slider;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.Strings;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.entities.bullet.ContinuousLaserBulletType;
import mindustry.game.EventType;
import mindustry.gen.Bullet;
import mindustry.gen.Groups;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Pal;
import mindustry.type.unit.MissileUnitType;
public class ShockwaveTowerModule implements DebugModule {
    public static final String ID = "shockwave-tower";
    public static final String CONFIG_PREFIX = "shockwavetower";
    public static final String KEY_RANGE = "range";
    public static final String KEY_RELOAD = "reload";
    public static final String KEY_SHAKE = "shake";
    public static final String KEY_CHECK_INTERVAL = "checkinterval";
    public static final String KEY_COOLDOWN_MULT = "cooldownmult";
    public static final String NAME_KEY = "debug.module.shockwavetower.name";
    public static final String NAME_DEFAULT = "震爆塔 / Shockwave Tower";
    public static final String KEY_RANGE_LABEL = "debug.module.shockwavetower.range";
    public static final String RANGE_LABEL = "范围 / Range";
    public static final String KEY_RELOAD_LABEL = "debug.module.shockwavetower.reload";
    public static final String RELOAD_LABEL = "冷却 / Reload";
    public static final String KEY_SHAKE_LABEL = "debug.module.shockwavetower.shake";
    public static final String SHAKE_LABEL = "震动 / Shake";
    public static final String KEY_CHECK_INTERVAL_LABEL = "debug.module.shockwavetower.checkInterval";
    public static final String CHECK_INTERVAL_LABEL = "检测间隔 / Check Interval";
    public static final String KEY_COOLDOWN_MULT_LABEL = "debug.module.shockwavetower.cooldownMult";
    public static final String COOLDOWN_MULT_LABEL = "冷却倍率 / Cooldown Multiplier";
    public static final String KEY_STATUS = "debug.module.shockwavetower.status";
    public static final String STATUS = "[lightgray]状态：";
    public static final String KEY_BAR_HEAT = "debug.module.shockwavetower.bar.heat";
    public static final String BAR_HEAT = "冷却 / Heat";
    public static final Color WAVE_COLOR = Pal.accent;
    public static final Color HEAT_COLOR = Pal.turretHeat;
    public static final float MIN_RANGE = 10f, MAX_RANGE = 400f;
    public static final float MIN_RELOAD = 10f, MAX_RELOAD = 1200f;
    public static final float MIN_SHAKE = 0f, MAX_SHAKE = 20f;
    public static final float MIN_CHECK_INTERVAL = 1f, MAX_CHECK_INTERVAL = 60f;
    public static final float MIN_COOLDOWN_MULT = 0.1f, MAX_COOLDOWN_MULT = 10f;
    //参数
    public float range = 110f;
    public float reload = 60f * 1.5f;
    public float shake = 2f;
    public float checkInterval = 8f;
    public float cooldownMultiplier = 1f;
    //
    public float reloadCounter = 0f;
    public float heat = 0f;
    public float checkTimer = 0f;
    private final Seq<Bullet> bulletTargets = new Seq<>();
    private final Seq<Unit> unitTargets = new Seq<>();
    @Override
    public String id() {return ID;}
    @Override
    public String displayName() {
        return Core.bundle.get(NAME_KEY, NAME_DEFAULT);
    }
    @Override
    public void attach(DebugBlock.DebugBuild build) {
        reloadCounter = Mathf.random(reload);
        heat = 0f;
        checkTimer = 0f;
        bulletTargets.clear();
        unitTargets.clear();
    }
    @Override
    public void detach(DebugBlock.DebugBuild build) {
        bulletTargets.clear();
        unitTargets.clear();
    }
    @Override
    public void update(DebugBlock.DebugBuild build) {
        reloadCounter += Time.delta;
        checkTimer += Time.delta;
        boolean checkReady = checkTimer >= checkInterval;
        if (reloadCounter >= reload && checkReady) {
            checkTimer = 0f;
            bulletTargets.clear();
            unitTargets.clear();
            float r = range;
            Groups.bullet.intersect(build.x - r, build.y - r, r * 2f, r * 2f, b -> {
                if (b.team == build.team) return;
                if (!b.within(build.x, build.y, r + 1f)) return;
                if (b.type instanceof ContinuousLaserBulletType laser) {
                    if (laserCrossesBuilding(b, build, laser)) {
                        Fx.hitSquaresColor.at(build.x, build.y, WAVE_COLOR);
                        b.remove();
                        return;
                    }
                }
                bulletTargets.add(b);
            });
            Groups.unit.intersect(build.x - r, build.y - r, r * 2f, r * 2f, u -> {
                if (u.team != build.team
                        && u.type instanceof MissileUnitType
                        && u.within(build.x, build.y, r + 1f)) {
                    unitTargets.add(u);
                }
            });
            if (bulletTargets.size > 0 || unitTargets.size > 0) {
                heat = 1f;
                reloadCounter = 0f;
                Fx.pointShockwave.at(build.x, build.y, range, WAVE_COLOR);
                Sounds.shockwaveTower.at(build.x, build.y, 1f + Mathf.range(0.15f), 1f);
                Effect.shake(shake, shake, build);

                for (var b : bulletTargets) {
                    Fx.hitSquaresColor.at(b.x, b.y, WAVE_COLOR);
                    b.remove();
                }
                for (var u : unitTargets) {
                    Fx.hitSquaresColor.at(u.x, u.y, WAVE_COLOR);
                    u.kill();
                }

                if (build.team == Vars.state.rules.defaultTeam) {
                    Events.fire(EventType.Trigger.shockwaveTowerUse);
                }
            }
        }

        heat = Mathf.clamp(heat - Time.delta / reload * cooldownMultiplier);
    }
    private boolean laserCrossesBuilding(Bullet b, DebugBlock.DebugBuild build,
                                         ContinuousLaserBulletType laser) {
        float dx = build.x - b.x;
        float dy = build.y - b.y;
        float len = Mathf.len(dx, dy);
        if (len < 0.01f) return true;
        float dirX = Mathf.cosDeg(b.rotation());
        float dirY = Mathf.sinDeg(b.rotation());
        float proj = dx * dirX + dy * dirY;
        if (proj < 0f) return false;
        float perp = Math.abs(dx * dirY - dy * dirX);
        float half = build.block.size * Vars.tilesize / 2f;
        if (perp > half) return false;
        float laserLen = laser.length;
        return proj <= laserLen + half;
    }
    @Override
    public void draw(DebugBlock.DebugBuild build) {
        if (heat <= 0.01f) return;
        float r = Mathf.clamp(range * heat, 0f, range);
        Draw.color(WAVE_COLOR, heat);
        Lines.stroke(2f * heat);
        Lines.circle(build.x, build.y, r);
        Draw.color();
    }
    @Override
    public void drawSelect(DebugBlock.DebugBuild build) {
        Drawf.dashCircle(build.x, build.y, range, WAVE_COLOR);
        Drawf.text(displayName(), build.x, build.y + range + 6f, WAVE_COLOR, 1f);
    }
    @Override
    public void buildConfig(DebugBlock.DebugBuild build, Table table, Runnable rebuild) {
        addSlider(build, table, label(KEY_RANGE_LABEL, RANGE_LABEL), KEY_RANGE, MIN_RANGE, MAX_RANGE, 1f, range, false);
        addSlider(build, table, label(KEY_RELOAD_LABEL, RELOAD_LABEL), KEY_RELOAD, MIN_RELOAD, MAX_RELOAD, 5f, reload, true);
        addSlider(build, table, label(KEY_SHAKE_LABEL, SHAKE_LABEL), KEY_SHAKE, MIN_SHAKE, MAX_SHAKE, 0.5f, shake, false);
        addSlider(build, table, label(KEY_CHECK_INTERVAL_LABEL, CHECK_INTERVAL_LABEL), KEY_CHECK_INTERVAL, MIN_CHECK_INTERVAL, MAX_CHECK_INTERVAL, 1f, checkInterval, true);
        addSlider(build, table, label(KEY_COOLDOWN_MULT_LABEL, COOLDOWN_MULT_LABEL), KEY_COOLDOWN_MULT, MIN_COOLDOWN_MULT, MAX_COOLDOWN_MULT, 0.1f, cooldownMultiplier, false);
        table.label(this::status).left().padTop(2f).row();
    }
    @Override
    public boolean configure(DebugBlock.DebugBuild build, Object value) {
        if (!(value instanceof String command)) return false;
        String[] parts = command.split(":");
        if (parts.length != 3 || !parts[0].equals(CONFIG_PREFIX)) return false;
        float amount;
        try {
            amount = Float.parseFloat(parts[2]);
        } catch (NumberFormatException e) {
            return false;
        }
        switch (parts[1]) {
            case KEY_RANGE -> range = Mathf.clamp(amount, MIN_RANGE, MAX_RANGE);
            case KEY_RELOAD -> reload = Mathf.clamp(amount, MIN_RELOAD, MAX_RELOAD);
            case KEY_SHAKE -> shake = Mathf.clamp(amount, MIN_SHAKE, MAX_SHAKE);
            case KEY_CHECK_INTERVAL -> checkInterval = Mathf.clamp(amount, MIN_CHECK_INTERVAL, MAX_CHECK_INTERVAL);
            case KEY_COOLDOWN_MULT -> cooldownMultiplier = Mathf.clamp(amount, MIN_COOLDOWN_MULT, MAX_COOLDOWN_MULT);
            default -> {
                return false;
            }
        }
        return true;
    }
    @Override
    public void write(DebugBlock.DebugBuild build, Writes write) {
        write.f(range);
        write.f(reload);
        write.f(shake);
        write.f(checkInterval);
        write.f(cooldownMultiplier);
        write.f(reloadCounter);
        write.f(heat);
        write.f(checkTimer);
    }

    @Override
    public void read(DebugBlock.DebugBuild build, Reads read, byte revision) {
        range = Mathf.clamp(read.f(), MIN_RANGE, MAX_RANGE);
        reload = Mathf.clamp(read.f(), MIN_RELOAD, MAX_RELOAD);
        shake = Mathf.clamp(read.f(), MIN_SHAKE, MAX_SHAKE);
        checkInterval = Mathf.clamp(read.f(), MIN_CHECK_INTERVAL, MAX_CHECK_INTERVAL);
        cooldownMultiplier = Mathf.clamp(read.f(), MIN_COOLDOWN_MULT, MAX_COOLDOWN_MULT);
        reloadCounter = read.f();
        heat = read.f();
        checkTimer = read.f();
    }
    @Override
    public boolean buildBars(DebugBlock.DebugBuild build, Table table) {
        table.add(new mindustry.ui.Bar(
                        () -> Core.bundle.get(KEY_BAR_HEAT, BAR_HEAT)
                                + " " + Mathf.round(heat * 100f) + "%",
                        () -> HEAT_COLOR,
                        () -> Mathf.clamp(heat, 0f, 1f)))
                .growX().height(18f).row();
        return true;
    }
    private String status() {
        String state = reloadCounter >= reload ? "[green]就绪[]" : "[lightgray]冷却中[]";
        return Core.bundle.get(KEY_STATUS, STATUS) + state
                + " / [accent]" + Mathf.round(heat * 100f) + "%[]";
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
            case KEY_RELOAD -> reload = Mathf.clamp(value, MIN_RELOAD, MAX_RELOAD);
            case KEY_SHAKE -> shake = Mathf.clamp(value, MIN_SHAKE, MAX_SHAKE);
            case KEY_CHECK_INTERVAL -> checkInterval = Mathf.clamp(value, MIN_CHECK_INTERVAL, MAX_CHECK_INTERVAL);
            case KEY_COOLDOWN_MULT -> cooldownMultiplier = Mathf.clamp(value, MIN_COOLDOWN_MULT, MAX_COOLDOWN_MULT);
        }
        build.configure(CONFIG_PREFIX + ":" + key + ":" + (integer ? Integer.toString((int) value) : Float.toString(value)));
    }
    private String format(float value, boolean integer) {
        return integer ? Integer.toString((int) value) : Strings.fixed(value, 2);
    }
    private String label(String key, String fallback) {
        return Core.bundle.get(key, fallback);
    }
}