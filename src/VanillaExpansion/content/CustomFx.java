package VanillaExpansion.content;
import VanillaExpansion.expand.effects.SkyLightningNewEffect;
import VanillaExpansion.expand.world.block.defense.TestPullRequestForceProjector;
import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import mindustry.Vars;
import mindustry.entities.*;
import mindustry.entities.abilities.*;
import mindustry.game.Team;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.units.UnitAssembler.*;
import static arc.graphics.g2d.Draw.*;
import static arc.graphics.g2d.Lines.*;
import static arc.math.Angles.*;
import static mindustry.Vars.*;
public class CustomFx{
    public static final Rand rand = new Rand();
    public static final Vec2 v = new Vec2();
    public static TextureRegion circleSoft = new TextureRegion();
    private static boolean circleSoftLoaded = false;
    public static void loadCircleSoft(){if (circleSoftLoaded || Core.atlas == null) return;circleSoft = Core.atlas.find("ve-circle-soft");circleSoftLoaded = true;}
    public static void load(){if (Vars.headless) return;loadCircleSoft();}
    public static final
        Effect instHitColor = new Effect(20f, 200f, e -> {
            Color c2 = e.color;color(c2);
            for (int i = 0; i < 2; i++) {
                color(c2);float m = i == 0 ? 1f : 0.5f;
                for (int j = 0; j < 5; j++) {
                    float rot = e.rotation + Mathf.randomSeedRange(e.id + j, 50f);
                    float w = 23f * e.fout() * m;
                    Drawf.tri(e.x, e.y, w, (80f + Mathf.randomSeedRange(e.id + j, 40f)) * m, rot);Drawf.tri(e.x, e.y, w, 20f * m, rot + 180f);
                }
            }
            e.scaled(10f, c -> {color(c2);stroke(c.fout() * 2f + 0.2f);circle(e.x, e.y, c.fin() * 30f);});
            e.scaled(12f, c -> {color(c2);randLenVectors(e.id, 25, 5f + e.fin() * 80f, e.rotation, 60f, (x, y) -> Fill.square(e.x + x, e.y + y, c.fout() * 3f, 45f));});
        }),
    instBombColor = new Effect(15f, 100f, e -> {
        Color c2 = e.color;
        if(e.data instanceof Color ce){c2 = ce;}
        color(c2);
        stroke(e.fout() * 4f);
        Lines.circle(e.x, e.y, 4f + e.finpow() * 20f);
        for(int i = 0; i < 4; i++){Drawf.tri(e.x, e.y, 6f, 80f * e.fout(), i*90 + 45);}
        color();
        for(int i = 0; i < 4; i++){Drawf.tri(e.x, e.y, 3f, 30f * e.fout(), i*90 + 45);}
        Drawf.light(e.x, e.y, 150f, c2, 0.9f * e.fout());
    }),
    instTrailColor = new Effect(30, e -> {
        Color c2 = e.color;
        for(int i = 0; i < 2; i++){color(c2);float m = i == 0 ? 1f : 0.5f;float rot = e.rotation + 180f;float w = 15f * e.fout() * m;
            Drawf.tri(e.x, e.y, w, (30f + Mathf.randomSeedRange(e.id, 15f)) * m, rot);Drawf.tri(e.x, e.y, w, 10f * m, rot + 180f);
        }
        Drawf.light(e.x, e.y, 60f, c2, 0.6f * e.fout());
    }),
    instShootColor = new Effect(24f, e -> {
        Color c2 = e.color;
        e.scaled(10f, b -> {color(Color.white, c2, b.fin());stroke(b.fout() * 3f + 0.2f);Lines.circle(b.x, b.y, b.fin() * 50f);});
        color(c2);
        for(int i : Mathf.signs){Drawf.tri(e.x, e.y, 13f * e.fout(), 85f, e.rotation + 90f * i);Drawf.tri(e.x, e.y, 13f * e.fout(), 50f, e.rotation + 20f * i);}
        Drawf.light(e.x, e.y, 180f, c2, 0.9f * e.fout());
    }),
    chainLightningBig = new Effect(30f, 808f, e -> {
        if(!(e.data instanceof Position p)) return;
        float tx = p.getX(), ty = p.getY(), dst = Mathf.dst(e.x, e.y, tx, ty);
        Tmp.v1.set(p).sub(e.x, e.y).nor();
        float normx = Tmp.v1.x, normy = Tmp.v1.y;
        float range = 18f;
        int links = Mathf.ceil(dst / range);
        float spacing = dst / links;
        Lines.stroke(3.5f * e.fout());
        Draw.color(Color.white, e.color, e.fin());
        Lines.beginLine();Lines.linePoint(e.x, e.y);
        rand.setSeed(e.id);
        for(int i = 0; i < links; i++){
            float nx, ny;
            if(i == links - 1){nx = tx;ny = ty;
            }else{float len = (i + 1) * spacing;Tmp.v1.setToRandomDirection(rand).scl(range/2f);nx = e.x + normx * len + Tmp.v1.x;ny = e.y + normy * len + Tmp.v1.y;}
            Lines.linePoint(nx, ny);
        }
        Lines.endLine();
    }).followParent(false).rotWithParent(false),
    shockwaveLightning = new Effect(30f, 400f, e -> {
        if(e.data instanceof Vec3 d){
            float stroke = e.rotation;
            float tx = d.x, ty = d.y, dst = Mathf.dst(e.x, e.y, tx, ty);
            Tmp.v1.set(new Vec2(tx, ty)).sub(e.x, e.y).nor();
            float normx = Tmp.v1.x, normy = Tmp.v1.y;
            float range = d.z;
            int links = Mathf.ceil(dst / range);
            float spacing = dst / links;
            Lines.stroke(stroke * e.fout());
            Draw.color(Color.white, e.color, e.fin() * 0.75f + 0.25f);
            Lines.beginLine();Lines.linePoint(e.x, e.y);
            rand.setSeed(e.id);
            for(int i = 0; i < links; i++){
                float nx, ny;
                if(i == links - 1){nx = tx;ny = ty;
                }else{float len = (i + 1) * spacing;Tmp.v1.setToRandomDirection(rand).scl(range/2f);nx = e.x + normx * len + Tmp.v1.x;ny = e.y + normy * len + Tmp.v1.y;}
                Lines.linePoint(nx, ny);
            }
            Lines.endLine();
        }
    }),
    skyLightning = new Effect(45f, 8000f, e -> {
        float fout = Mathf.clamp(e.fout() * 1.5f - 0.5f);
        float stroke = 2.5f * tilesize;
        boolean hasLinks = true;
        if(e.data instanceof SkyLightningNewEffect.SkyLightningData d){
            stroke = d.stroke;
            hasLinks = d.links;
        }
        float height = Core.camera.height * 0.5f - e.y + Core.camera.position.y;
        float max = 1000f * tilesize;
        //取种间隔
        float interval = 10f * tilesize;
        //正弦波周期长度
        float sint = 90f * tilesize;
        //正弦波下偏移周期数
        float sino = 0.3f * e.fout(Interp.pow2In);
        //正弦波振幅
        float mag = 3.5f * tilesize;
        //取种随机波动的范围
        float grx = 7.5f * tilesize;
        float gry = 2.5f * tilesize;
        //取种随机大尺度波动的范围
        float lrx = 60f * tilesize;
        float lry = 10f * tilesize;
        float lri = 60f * tilesize;
        //完全随机振动的范围
        float sr = 1f * tilesize;
        //细条范围倍率
        float submul = 3f;
        //落点正弦波收缩区域高度范围
        float sh = 90f * tilesize;
        Seq<Vec2> points = Seq.with(new Vec2(e.x, e.y));
        Seq<Vec2> subPoints = Seq.with(new Vec2(e.x, e.y));
        float px, py, sinprog, h, sinx, lup, ldown, lprog;
        for(int i = 0; i * interval < Math.min(height, max) + 2 * interval; i++){
            h = i * interval + interval;
            sinprog = Mathf.clamp(h / sh);
            sinx = mag * sinprog * Mathf.sin(Mathf.PI2 * (h / sint - sino));
            px = e.x + sinx + Mathf.randomSeedRange(e.id + (long) i * 2, grx);
            py = e.y + h + Mathf.randomSeedRange(e.id + 1 + (long) i * 2, gry);
            lprog = h % lri;
            ldown = h - lprog;
            lup = h - lprog + lri;
            px += Mathf.lerp(h <= lri ? 0 : Mathf.randomSeedRange(e.id + Mathf.floor(ldown), lrx),
                        Mathf.randomSeedRange(e.id + Mathf.floor(lup), lrx), lprog / lri);
            py += Mathf.lerp(h <= lri ? 0 : Mathf.randomSeedRange(e.id + Mathf.floor(ldown), lry),
                        Mathf.randomSeedRange(e.id + Mathf.floor(lup), lry), lprog / lri);
            px += Mathf.range(sr) * fout;
            py += Mathf.range(sr) * fout;
            points.add(new Vec2(px, py));
            if(Mathf.randomSeed((long) e.id * 2 + i, 1f) >= 0.8f) continue;
            px += Mathf.range(sr) * fout * submul;
            py += Mathf.range(sr) * fout * submul;
            subPoints.add(new Vec2(px, py));
        }
        Seq<Vec2> links = new Seq<>();
        if(hasLinks) {
            for (int i = 1; i < points.size - 2; i++) {
                if (Mathf.randomSeed((long) e.id * 3 + i, 1f) < 0.85f) continue;
                links.add(new Vec2(i, Math.min(points.size - 1, i + 1 + Mathf.randomSeed((long) e.id * 4 + i, 15))));
            }
        }
        Draw.color(e.color);
        Lines.stroke(stroke * Mathf.clamp(fout * 1.5f - 0.5f) * 0.25f);
        Lines.beginLine();
        for(int i = 0; i < subPoints.size; i++){
            Lines.linePoint(subPoints.get(i));
        }
        Lines.endLine();
        Lines.stroke(stroke * fout * fout);
        Lines.beginLine();
        for(int i = 0; i < points.size; i++){
            Lines.linePoint(points.get(i));
        }
        Lines.endLine();
        if(hasLinks) {
            float startX, startY, endX, endY, lx, ly;
            int start, end;
            for (int i = 0; i < links.size; i++) {
                start = Mathf.floor(links.get(i).x);
                end = Mathf.floor(links.get(i).y);
                startX = points.get(start).x;
                startY = points.get(start).y;
                endX = points.get(end).x;
                endY = points.get(end).y;
                Lines.stroke(stroke * 0.33f * fout);
                Lines.beginLine();
                Lines.linePoint(startX, startY);
                for (int j = start + 1; j < end; j++) {
                    lx = Mathf.lerp(startX, endX, (float) (j - start) / (end - start));
                    ly = Mathf.lerp(startY, endY, (float) (j - start) / (end - start));
                    sinx = mag * 2f * Mathf.sin(Mathf.PI * (ly / sint - 0.5f * sino));
                    lx += sinx + Mathf.randomSeedRange((long) e.id * 5 + (long) j * 2, 6f * tilesize);
                    ly += Mathf.randomSeedRange((long) e.id * 5 + (long) j * 2 + 1, 4f * tilesize);
                    Lines.linePoint(lx, ly);
                }
                Lines.linePoint(endX, endY);
                Lines.endLine();
            }
        }
        if(points.size > 1) {
            float x1, y1, x2, y2, randx, randy;
            float prog = Mathf.clamp(e.fin() * 3 - 2);
            float prog2 = Mathf.clamp(e.fout() * 2);
            Draw.alpha(prog2);
            Lines.stroke(stroke * 0.5f * prog2);
            float prog3 = (1 - prog2) * (1 - prog2);
            for (int i = 0; i + 1 < points.size; i++) {
                Vec2 p1 = points.get(i);
                Vec2 p2 = points.get(i + 1);
                x1 = Mathf.lerp(p1.x, p2.x, prog * 0.5f);
                y1 = Mathf.lerp(p1.y, p2.y, prog * 0.5f);
                x2 = Mathf.lerp(p2.x, p1.x, prog * 0.5f);
                y2 = Mathf.lerp(p2.y, p1.y, prog * 0.5f);
                randx = Mathf.randomSeedRange(e.id + (long) i * 2, stroke * 1.5f) * prog3;
                randy = Mathf.randomSeedRange(e.id + (long) i * 2 + 1, stroke * 0.5f) * prog3;
                x1 += randx;
                x2 += randx;
                y1 += randy;
                y2 += randy;
                Lines.line(x1, y1, x2, y2);
            }
        }
        Draw.color(Color.white);
        Lines.stroke(stroke * fout * fout * 0.5f);
        Lines.beginLine();
        for(int i = 0; i < points.size; i++){
            Lines.linePoint(points.get(i));
        }
        Lines.endLine();
    }),
    mortarShoot = new Effect(60f, 40f, e -> {
        color(e.color);
        Lines.stroke(1.25f*e.fout());
        float mul = 1;
        float spread = 15f * mul + 5f;
        float prog = e.fin() * e.fout() * 4;
        rand.setSeed(e.id);
        for(int i = 0; i < 20 * mul; i++){
            float ang = e.rotation + rand.range(10f);
            v.trns(ang, rand.random(e.fin() * 55f));
            Lines.lineAngle(e.x + v.x / 2 + rand.range(spread) * e.fin(), e.y + v.y * prog + rand.range(spread) * prog + 20 * prog, ang, e.fout() * 10f * rand.random(1f));
        }
    }),
    shieldBreakProjector = new Effect(40, e -> {
        color(e.color);
        stroke(3f * e.fout());
        if(e.data instanceof ForceFieldAbility ab){Lines.poly(e.x, e.y, ab.sides, e.rotation + e.fin(), ab.rotation);return;
        }else if(e.data instanceof TestPullRequestForceProjector ab){Lines.poly(e.x, e.y, ab.sides, e.rotation + e.fin(), ab.shieldRotation);return;}
        Lines.poly(e.x, e.y, 6, e.rotation + e.fin());
    }).followParent(true),
    shockwaveSparks = new Effect(75f, e -> {
        color(e.color);
        Lines.stroke(1.25f + 1.25f*e.fout());
        float mul = 1;
        if(e.data instanceof Float f){
            mul = f / 15f;
        }
        float spread = 15f * mul + 5f;
        rand.setSeed(e.id);
        for(int i = 0; i < 20 * mul; i++){
            float ang = e.rotation + rand.range(17f);
            v.trns(ang, rand.random(e.fin() * 55f));
            Lines.lineAngle(e.x + v.x + rand.range(spread), e.y + v.y + rand.range(spread), ang, e.fout() * 10f * rand.random(1f));
        }
    }),
    shockwaveSparksSmall = new Effect(60f, e -> {
        color(e.color);
        Lines.stroke(0.75f + 0.75f*e.fout());
        float spread = 20f;
        rand.setSeed(e.id);
        for(int i = 0; i < 5; i++){float ang = e.rotation + rand.range(17f);v.trns(ang, rand.random(e.fin() * 55f));Lines.lineAngle(e.x + v.x + rand.range(spread), e.y + v.y + rand.range(spread), ang, e.fout() * 10f * rand.random(1f));}
    }),
    shockwaveHitGround = new Effect(50f, 100f, e -> {
        float rad = 5 * tilesize;
        e.scaled(7f, b -> {color(Team.crux.color, b.fout());Fill.circle(e.x, e.y, rad);});
        color(Team.crux.color);
        stroke(e.fout() * 6f);
        Lines.circle(e.x, e.y, rad);
        int points = 8;
        float offset = Mathf.randomSeed(e.id, 360f);
        for(int i = 0; i < points; i++){
            float angle = i* 360f / points + offset;
            //for(int s : Mathf.zeroOne){
            Drawf.tri(e.x + Angles.trnsx(angle, rad), e.y + Angles.trnsy(angle, rad), 6f, 80f * e.fout(), angle/* + s*180f*/);
            //}
        }
        Draw.z(Layer.blockUnder + 0.25f);
        Fill.circle(e.x, e.y, 12f * e.fout());
        color();
        Fill.circle(e.x, e.y, 6f * e.fout());
        Drawf.light(e.x, e.y, rad * 1.6f, Team.crux.color, e.fout());
    }),
    shockwaveChargeLine = new Effect(360f, 100f, e -> {
        if(e.data instanceof Vec3 d){
            float dx = d.x;
            float dy = d.y;
            float delay = d.z;
            float life = 30f;
            if(e.fin() * e.lifetime <= delay + life && e.fin() * e.lifetime >= delay){
                float fin = Mathf.clamp((e.fin() * e.lifetime - delay) / life);
                float fout = (1 - fin) * (1 - fin);
                float s = e.rotation;
                float stroke = s * fout * 10 / Mathf.clamp(30 - delay, 10, 30);
                Lines.stroke(stroke);
                Draw.z(Layer.flyingUnitLow - 5f);
                Draw.blend(Blending.additive);
                Draw.color(e.color.cpy().lerp(Color.white, 0.25f - 0.25f * fin));
                Draw.alpha((1 - fin) * Mathf.clamp((delay + 5f) / 30f));
                Lines.line(e.x, e.y, e.x + dx, e.y + dy);
                Drawf.light(e.x, e.y, e.x + dx, e.y + dy, stroke, e.color, 1 - fin);
                Draw.blend();
            }
        }
    }),
    shockwaveChargeLineDark = new Effect(360f, 100f, e -> {
        if(e.data instanceof Vec3 d){
            float dx = d.x;
            float dy = d.y;
            float delay = d.z;
            float life = 30f;
            if(e.fin() * e.lifetime <= delay + life && e.fin() * e.lifetime >= delay){
                float fin = Mathf.clamp((e.fin() * e.lifetime - delay) / life);
                float fout = (1 - fin) * (1 - fin);
                float s = e.rotation;
                Lines.stroke(s * fout);
                Draw.color(e.color.cpy().lerp(Color.white, 0.5f - 0.5f * fin));
                Draw.z(Layer.effect);
                Lines.line(e.x, e.y, e.x + dx, e.y + dy);
                Drawf.light(e.x, e.y, e.x + dx, e.y + dy, s * fout, e.color, 1 - fin);
                Draw.z(Layer.effect + 0.1f);
                Draw.color(Color.black);
                Draw.alpha(1 - fin);
                Lines.line(e.x, e.y, e.x + dx, e.y + dy);
            }
        }
    }),
    shockwaveSquareParticle = new Effect(90f, 40f, e -> {
        rand.setSeed(e.id);
        float life = rand.random(0.45f, 1f) * rand.random(0.45f, 1f) * 90f;
        float fout = Mathf.clamp((life - e.fin() * 90f) / life);
        float size = e.rotation * tilesize * fout * fout * fout;
        Draw.z(Layer.effect);
        Draw.color(e.color.cpy().lerp(Color.white, 0.25f * fout));
        Draw.alpha(fout);
        float ex = e.x + Mathf.range(1f);
        float ey = e.y + Mathf.range(1f);
        Fill.square(ex, ey, size);
        Draw.z(Layer.fogOfWar - 0.9f);
        float shadowA = Mathf.clamp(e.fout() * 12 - 11f);
        Drawf.squareShadow(ex, ey, size * 2f, shadowA);
        Drawf.squareShadow(ex, ey, size * 2f, shadowA);
        Drawf.light(ex, ey, size, e.color, fout);
    }),
    shockwaveWave = new Effect(180f, 400f * 36f * 1.1f, e -> {
        float fin = e.fin() * e.fin();
        float r = 400f * 36f;
        float max = 30;
        float camR = Mathf.dst(Core.camera.width, Core.camera.height) / 2f;
        float camDst = Mathf.dst(Core.camera.position.x, Core.camera.position.y, e.x, e.y);
        for(int i = 0; i < max; i++){
            float mul = (i / max) * (i / max);
            float stroke = 120f * mul;
            float rr = (r + stroke * 2f * (1 - mul)) * fin;
            if(camDst + camR < rr - 240f) break;
            float a = 0.5f - i / (max * 2f);
            Draw.z(Layer.fogOfWar - 1f);
            Draw.blend(Blending.additive);
            Draw.color(e.color);
            Draw.alpha(a);
            Lines.stroke(stroke);
            Lines.circle(e.x, e.y, rr);
            Draw.z(Layer.fogOfWar - 0.9f);
            Draw.blend();
            Draw.color(Color.black);
            Draw.alpha(a * a * a * 8f);
            Lines.circle(e.x, e.y, rr);
        }
    }),
    shockwaveOrbCurrent = new Effect(55f, 100f, e -> {
        rand.setSeed(e.id);
        float mul = rand.range(1f);
        rand.setSeed(e.id - 2);
        float rot = rand.range(180f);
        float max = 60f;
        float time = 30f;
        float size = tilesize * 0.35f;
        Draw.blend(Blending.additive);
        Draw.z(Layer.fogOfWar - 0.8f);
        for(int i = 0; i < max; i++){
            float delay = i / max * time;
            float delayScale = delay / e.lifetime;
            float duration = e.lifetime - time;
            float prog = e.fin() > delayScale ? Mathf.clamp((duration - (e.lifetime * e.fin() - delay)) / duration) : 0;
            if(prog <= 0) continue;
            float angle = i / max * 180f;
            float dx = Mathf.cosDeg(angle) * e.rotation;
            float dy = Mathf.sinDeg(angle) * mul * e.rotation;
            float px = e.x + dx * Mathf.cosDeg(rot) + dy * Mathf.cosDeg(rot + 90);
            float py = e.y + dx * Mathf.sinDeg(rot) + dy * Mathf.sinDeg(rot + 90);
            Draw.color(e.color.cpy().lerp(Color.white, 0.25f * prog));
            Draw.alpha(20 * prog / max);
            Fill.circle(px, py, size * prog * Mathf.sinDeg(angle));
        }
        Draw.blend();
        Draw.color();
    }),
    annihilateInterrupt = new Effect(40f, e -> {
        color(Team.sharded.color.cpy().mul(1.5f), Team.sharded.color.cpy(), e.fin());
        float w = 8f * e.fout();
        float l = 80f * (0.25f * e.fout() + 0.75f);
        float a = 20f;
        if(e.data instanceof Float f){
            w *= f;
            l *= f;
        }
        Drawf.tri(e.x, e.y, w, l, e.rotation + a);
        Drawf.tri(e.x, e.y, w, l, e.rotation - a);
        Drawf.tri(e.x, e.y, w, l, e.rotation + a + 180f);
        Drawf.tri(e.x, e.y, w, l, e.rotation - a + 180f);
    }),
    annihilateChargeStop = new Effect(60, e -> {
        float radius = e.data instanceof Float f ? f : 160f;
        e.scaled(20f, c -> {
            color(e.color, 0.9f);
            stroke(c.fout() * 12f + 0.1f);
            randLenVectors(e.id, (int)(radius * 1.2f), radius/2f + c.finpow() * radius*1.25f, (x, y) -> lineAngle(c.x + x, c.y + y, Mathf.angle(x, y), c.fout() * 5 + 1f));
        });
        color(e.color, e.fout() * 0.9f);
        stroke(e.fout() * 6f);
        Lines.circle(e.x, e.y, radius);
    }),
    orbitStrikeSparks = new Effect(240, 8000f, e -> {
        float radius = e.data instanceof Float f ? f : 40f;
        e.scaled(radius * 0.5f + 120f, c -> {
            color(e.color.cpy().lerp(Color.white, e.fout()), 1f);
            stroke(c.fout() * 12f * (80 / radius) + 0.1f);
            randLenVectors(e.id, (int)(radius * 0.3), radius/2f + c.finpow() * radius*4f, (x, y) -> {
                lineAngle(c.x + x, c.y + y, Mathf.angle(x, y), c.fout() * 20f + 1f);
                Drawf.light(c.x + x, c.y + y, c.fout() * 40f, e.color, c.fout());
            });
        });
    }),
    orbitStrikeScorch = new Effect(600, 8000f, e -> {
        float radius = e.data instanceof Float f ? f : 120f;
        Draw.blend();
        Draw.color(Color.black);
        Draw.z(Layer.floor + 0.1f);
        Draw.alpha(Mathf.clamp(e.fout() * 5f));
        Draw.rect(circleSoft, e.x, e.y, radius * 4f, radius * 4f);
        float cs = Core.camera.height;
        float cx = Core.camera.position.x;
        float cy = Core.camera.position.y;
        float cz = cs * 0.5f * 1f;
        for(int i = 0; i < 4; i++) {
            float r = radius - i * tilesize * 1.75f;
            float h = - i * tilesize - tilesize;
            float px = (cx / cz - e.x / h) / (1 / cz - 1 / h);
            float py = (cy / cz - e.y / h) / (1 / cz - 1 / h);
            float ar = cz * (r / (cz - h));
            Draw.blend(Blending.additive);
            Draw.color(e.color);
            Draw.alpha((4 - i) / 4f * e.fout() + (Vars.state.isPaused() ? 0f : Mathf.range(0.05f)));
            Lines.stroke(ar * 0.033f);
            Lines.circle(px, py, ar);
        }
        float r = radius - 5 * tilesize * 1.75f;
        float h = - 6 * tilesize;
        float px = (cx / cz - e.x / h) / (1 / cz - 1 / h);
        float py = (cy / cz - e.y / h) / (1 / cz - 1 / h);
        float ar = cz * (r / (cz - h));
        Draw.color(e.color);
        Draw.alpha(Mathf.clamp(e.fout() * 3f) * 0.2f);
        Draw.rect(circleSoft, px, py, ar * 4, ar * 4);
        Draw.blend();
        Draw.color(Color.black);
        Draw.alpha(Mathf.clamp(e.fout() * 5f));
        Draw.rect(circleSoft, px, py, ar * 2, ar * 2);
    });
}