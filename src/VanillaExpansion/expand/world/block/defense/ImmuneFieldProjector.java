package VanillaExpansion.expand.world.block.defense;
import arc.Core;
import arc.audio.Sound;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.struct.ObjectMap;
import arc.struct.Seq;
import arc.util.Align;
import arc.util.Log;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.ctype.ContentType;
import mindustry.entities.Units;
import mindustry.gen.Building;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.logic.LAccess;
import mindustry.type.StatusEffect;
import mindustry.ui.Styles;
import mindustry.world.Block;
import mindustry.world.blocks.payloads.Payload;
import mindustry.world.blocks.payloads.PayloadBlock;
import mindustry.world.meta.BlockStatus;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;
import mindustry.world.meta.StatValues;

import static mindustry.Vars.*;
public class ImmuneFieldProjector extends PayloadBlock {
    public ImmuneFieldProjector(String name) {
        super(name);
        outputsPayload = false;
        acceptsPayload = true;
        update = true;
        rotate = false;
        solid = true;
        size = 2;
        payloadSpeed = 1f;
        hasPower = true;
        lightColor = Pal.powerLight;
        canOverdrive = true;
    }
    public float radius = 10 * tilesize;
    public float baseCheckInterval = 20f;
    public float pullRadius = 4 * tilesize;
    public float pullForce = 0.1f;
    public boolean lighting = true;
    public boolean topSprite = false;
    public float maxRadiusMultiplier = 3;
    public Sound activateSound = Sounds.none;
    public Sound deactivateSound = Sounds.none;
    public Sound inputSound = Sounds.none;
    public Sound outputSound = Sounds.none;
    public float soundVolume = 0.5f;
    public Sound activeSound = Sounds.none;
    public float activeSoundVolume = 0.02f;
    public Sound nonactiveSound = Sounds.none;
    public float nonactiveSoundVolume = 0.02f;
    public boolean drawUnitAffected = false;
    public ObjectMap<Block, Seq<StatusEffect>> plans = new ObjectMap<>();

    public TextureRegion glowRegion = new TextureRegion();
    public TextureRegion topRegion = new TextureRegion();

    @Override
    public void load() {
        super.load();
        if(headless) return;
        glowRegion = Core.atlas.find(name + "-glow");
        topRegion = Core.atlas.find(name + "-top");
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        Drawf.dashCircle(x * tilesize + offset, y * tilesize + offset, radius, player.team().color);
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(Stat.range, radius / tilesize, StatUnit.blocks);
        stats.add(Stat.output, t -> {
            t.clearChildren();
            t.left().defaults().left().padLeft(4);

            for(ObjectMap.Entry<Block, Seq<StatusEffect>> entry : plans){
                t.table(Styles.grayPanel, t2 -> {
                    t2.left().defaults().left().pad(4);
                    t2.table(null, r -> {
                        r.left().defaults().left().padRight(6);
                        r.add("[lightgray]" + Core.bundle.get("stat.input") + ":[]").left();
                        r.image(entry.key.uiIcon).size(24).padRight(2);
                        r.add(entry.key.localizedName).color(Color.white).padRight(8);
                    }).growX().row();
                    t2.table(null, r -> {
                        r.left().defaults().left().padRight(6);
                        r.add("[lightgray]" + Core.bundle.get("stat.immunestatus") + ":[]").left();
                        for(int i = 0; i < entry.value.size; i++){
                            Object o = entry.value.get(i);
                            if(o instanceof StatusEffect e){
                                r.image(e.uiIcon).size(24).padRight(2);
                                r.add(e.localizedName).color(Pal.accent).padRight(8);
                            }else if(o instanceof String s){
                                StatusEffect e = content.getByName(ContentType.status, s);
                                r.image(e.uiIcon).size(24).padRight(2);
                                r.add(e.localizedName).color(Pal.accent).padRight(8);
                            }
                        }
                    }).growX().row();
                }).growX().pad(5).row();
            }
        });
    }

    public class ImmuneFieldProjectorBuild extends PayloadBlockBuild<Payload> {
        public float actualRad = 0;
        public boolean wasActive = false;
        public float timer;
        public boolean foundUnits = false;
        public Seq<StatusEffect> currentImmunities = new Seq<>();
        public boolean hadPayload = false;
        public Seq<Unit> affectUnits = new Seq<>();

        @Override
        public void drawSelect(){
            Drawf.dashCircle(x, y, actualRad, team.color);
            if(!headless && wasActive && hadPayload){
                Seq<StatusEffect> es = new Seq<>();
                for(Object o : currentImmunities){
                    if(o instanceof StatusEffect e){
                        es.add(e);
                    }else if(o instanceof String s){
                        StatusEffect e = content.getByName(ContentType.status, s);
                        es.add(e);
                    }
                }
                float dy = size * tilesize / 2f + tilesize;
                float n = currentImmunities.size;
                for(int i = 0; i < n; i++){
                    Draw.z(Layer.plans);
                    float size = tilesize;
                    float dx = - 0.5f * (size * n + size * 0.2f * Mathf.clamp(n - 1)) + tilesize / 2f;
                    float px = dx + size * i * 1.2f + x;
                    Object o = currentImmunities.get(i);
                    TextureRegion r = new TextureRegion();
                    if(o instanceof StatusEffect e){
                        r = e.uiIcon;
                    }else if(o instanceof String s){
                        StatusEffect e = content.getByName(ContentType.status, s);
                        r = e.uiIcon;
                    }
                    Draw.rect(r, px, y + dy, size, size);
                }
            }
        }

        public boolean fieldActive(){
            if(efficiency <= 0.1){
                return false;
            }
            if(!(payload != null && payload.content() instanceof Block b && plans.containsKey(b))){
                return false;
            }
            return enabled;
        }
        public Seq<StatusEffect> getImmunities(){
            for(ObjectMap.Entry<Block, Seq<StatusEffect>> entry : plans.entries()){
                if(payload != null && payload.content() instanceof Block b && b == entry.key){
                    return entry.value;
                }
            }
            return new Seq<>();
        }
        @Override
        public void updateTile() {
            super.updateTile();
            if (fieldActive()) {
                if (!wasActive && !headless) {
                    activateSound.at(x, y, 1f, soundVolume);
                }
                wasActive = true;
                timer += Time.delta;
                if (timer >= baseCheckInterval) {
                    foundUnits = false;
                    timer = 0f;
                    if (Units.any(x - actualRad, y - actualRad, actualRad * 2, actualRad * 2, unit -> unit.team == team)) {
                        foundUnits = true;
                    }
                }
                if(foundUnits){
                    currentImmunities = getImmunities();
                    if(drawUnitAffected) affectUnits.clear();
                    Units.nearby(team, x - actualRad, y - actualRad, actualRad * 2, actualRad * 2, unit -> {
                        float d = Mathf.dst(unit.x, unit.y, x, y);
                        if(d <= actualRad - unit.hitSize / 2){
                            for(Object o : currentImmunities){
                                if(o instanceof StatusEffect e){
                                    if(unit.hasEffect(e)) unit.unapply(e);
                                }else if(o instanceof String s){
                                    StatusEffect e = content.getByName(ContentType.status, s);
                                    if(unit.hasEffect(e)) unit.unapply(e);
                                }
                            }
                            if(drawUnitAffected) affectUnits.add(unit);
                            if(pullForce > 0) {
                                float extra = d - (actualRad - unit.hitSize / 2 - pullRadius);
                                if (extra > 0) {
                                    Tmp.v3.set(unit).sub(new Vec2(x, y)).nor().scl(pullForce * extra);
                                    Tmp.v3.setAngle(180f + Mathf.atan2(unit.x - x, unit.y - y) * Mathf.radiansToDegrees);
                                    unit.impulse(Tmp.v3);
                                }
                            }
                        }
                    });
                }
                float r = Math.min(radius * efficiency * timeScale(), radius * maxRadiusMultiplier);
                actualRad = Mathf.approachDelta(actualRad, r, 0.1f + 0.1f * Math.abs(r - actualRad));
                if(!headless){
                    control.sound.loop(activeSound, new Vec2(x, y), activeSoundVolume);
                }
            } else {
                if (wasActive && !headless) {
                    deactivateSound.at(x, y, 1f, soundVolume);
                }
                wasActive = false;
                actualRad = Mathf.approachDelta(actualRad, 0, 0.1f + 0.1f * Math.abs(actualRad));
                if(Float.isNaN(actualRad) || actualRad < 0){
                    actualRad = 0;
                }
                if(hadPayload && !headless){
                    control.sound.loop(nonactiveSound, new Vec2(x, y), nonactiveSoundVolume);
                }
            }
            if(payload != null && !hadPayload){
                if(!headless){
                    inputSound.at(x, y, 1f, soundVolume);
                }
                hadPayload = true;
            }
            if(payload == null && hadPayload){
                if(!headless) {
                    outputSound.at(x, y, 1f, soundVolume);
                }
                hadPayload = false;
            }
        }
        @Override
        public BlockStatus status(){
            if(!enabled) return BlockStatus.logicDisable;
            if(payload == null) return BlockStatus.noOutput;
            return wasActive ? BlockStatus.active : BlockStatus.noInput;
        }
        @Override
        public void draw() {
            if(headless) return;
            Draw.rect(region, x, y);
            Draw.z(Layer.blockOver);
            drawPayload();
            if(topSprite)Draw.rect(topRegion, x, y);
            if(wasActive){
                if(lighting) {
                    Drawf.light(x, y, actualRad * 2f, lightColor, 1f);
                }
            }
            Lines.stroke(1.5f);
            if(hadPayload) {
                Draw.color(Pal.powerLight);
                Draw.blend(Blending.additive);
                Draw.z(Layer.blockBuilding + 1f);
                float prog = Mathf.clamp(actualRad / radius);
                Draw.alpha(prog * 0.5f);
                Draw.rect(glowRegion, x, y);
                Draw.rect(topRegion, x, y);
                Draw.alpha(Mathf.clamp(Mathf.sin(Time.time / 15f) * 0.5f + 0.5f - prog) * 0.25f);
                Draw.rect(topRegion, x, y);
                Draw.blend();
                Drawf.light(x, y, 0.5f * tilesize, Draw.getColor(), 0.25f);
            }
            Draw.color(team.color);
            Draw.z(Layer.effect);
            float fra = 0.25f * Mathf.clamp((actualRad - size * tilesize / 2f) / (radius - size * tilesize / 2f));
            Lines.arc(x, y, actualRad, fra, Time.time);
            Lines.arc(x, y, actualRad, fra, Time.time + 120f);
            Lines.arc(x, y, actualRad, fra, Time.time - 120f);
            if(wasActive && drawUnitAffected){
                for(Unit u : affectUnits){
                    Lines.arc(u.x, u.y, u.hitSize * 1.25f, 0.33f, Time.time * 2f);
                    Lines.arc(u.x, u.y, u.hitSize * 1.25f, 0.33f, Time.time * 2f + 180f);
                }
            }
            Draw.color();
        }
        @Override
        public boolean acceptUnitPayload(Unit unit){
            return false;
        }
        @Override
        public boolean acceptPayload(Building source, Payload payload){
            return this.payload == null && super.acceptPayload(source, payload) && payload.fits(size);
        }
        @Override
        public double sense(LAccess sensor){
            return switch(sensor) {
                case efficiency -> hadPayload ? efficiency : 0;
                case range -> actualRad;
                default -> super.sense(sensor);
            };
        }
    }
}
