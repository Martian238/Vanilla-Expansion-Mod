package VanillaExpansion.expand.bullets;

import arc.Core;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Interp;
import arc.math.Mathf;
import arc.math.geom.Vec2;
import arc.math.geom.Vec3;
import arc.util.Time;
import mindustry.content.Fx;
import mindustry.entities.bullet.BasicBulletType;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;

import static mindustry.Vars.headless;
import static mindustry.Vars.tilesize;
import static mindustry.type.UnitType.shadowTX;
import static mindustry.type.UnitType.shadowTY;

public class DamnYouAnukenBulletType extends BasicBulletType {
    public DamnYouAnukenBulletType () {
        shrinkX = shrinkY = 0;
        hittable = absorbable = reflectable = false;
        speed = 1f;
        lifetime = 600f;
        hitSize = 6 * tilesize;
        hitEffect = Fx.reactorExplosion;
        despawnEffect = Fx.none;
        hitShake = despawnShake = 16f;
        damage = 0f;
        splashDamage = 9f;
        splashDamageRadius = 10 * tilesize;
        hitSound = despawnSound = Sounds.explosionReactor;
        hitSoundPitchRange = 0;
        despawnHit = true;
    }

    public String sprite = "cat";
    public TextureRegion cubeRegion = new TextureRegion();
    @Override
    public void load(){
        if(headless) return;
        cubeRegion = Core.atlas.find(sprite);
    }

    public float size = 6 * tilesize;
    public float ySwing = 45f;
    public float ySwingScl = 21f;
    public float xSwing = 25f;
    public float xSwingScl = 7f;
    public float yBounce = 0.3f;
    public float yBounceScl = 5f;
    public float boomBounce = 0.3f;

    @Override
    public void draw(Bullet b){
        if(headless) return;
        //y旋转优先，dz和dy所在yOz平面始终平行于y轴
        float ysa = ySwing * Mathf.cos(Time.time / ySwingScl);
        float xsa = xSwing * Mathf.cos(Time.time / xSwingScl);
        float yMul = 1 + yBounce * Mathf.cos(Time.time / yBounceScl);
        float yMulAnti = 2 - yMul;
        float boomProg = b.fin() * 3f;
        float boomMul = 1 + b.fin() * boomBounce * Mathf.sin(boomProg * boomProg * boomProg * boomProg);
        float launchMul = Mathf.clamp(b.fin() * lifetime / 30f);
        launchMul = Mathf.sqrt(Math.max(launchMul, 0.01f));
        float cameraScale = 1;
        float cs = Core.camera.height;
        float cx = Core.camera.position.x;
        float cy = Core.camera.position.y;
        float cz = cs * 0.5f * cameraScale;

        float cys = Mathf.cosDeg(ysa), sys = Mathf.sinDeg(ysa);
        float cxs = Mathf.cosDeg(xsa), sxs = Mathf.sinDeg(xsa);
        Vec3 dx = new Vec3(cys, 0, - sys);
        Vec3 dy = new Vec3(sys * -sxs, cxs, cys * -sxs);
        Vec3 dz = new Vec3(sys * cxs, sxs, cys * cxs);

        float mul = size * boomMul * launchMul;
        dx.x *= mul * yMulAnti;
        dx.y *= mul * yMulAnti;
        dx.z *= mul * yMulAnti;
        dy.x *= mul * yMul;
        dy.y *= mul * yMul;
        dy.z *= mul * yMul;
        dz.x *= mul * yMulAnti;
        dz.y *= mul * yMulAnti;
        dz.z *= mul * yMulAnti;

        float height = size * Mathf.sqrt(3);
        Vec3 p1 = cubePoint(1, b, height, dx, dy, dz);
        Vec3 p2 = cubePoint(2, b, height, dx, dy, dz);
        Vec3 p3 = cubePoint(3, b, height, dx, dy, dz);
        Vec3 p4 = cubePoint(4, b, height, dx, dy, dz);
        Vec3 p5 = cubePoint(5, b, height, dx, dy, dz);
        Vec3 p6 = cubePoint(6, b, height, dx, dy, dz);
        Vec3 p7 = cubePoint(7, b, height, dx, dy, dz);
        Vec3 p8 = cubePoint(8, b, height, dx, dy, dz);

        float stx = shadowTX / 10f;
        float sty = shadowTY / 10f;
        Vec2 sp1 = shadowPoint(p1, stx, sty);
        Vec2 sp2 = shadowPoint(p2, stx, sty);
        Vec2 sp3 = shadowPoint(p3, stx, sty);
        Vec2 sp4 = shadowPoint(p4, stx, sty);
        Vec2 sp5 = shadowPoint(p5, stx, sty);
        Vec2 sp6 = shadowPoint(p6, stx, sty);
        Vec2 sp7 = shadowPoint(p7, stx, sty);
        Vec2 sp8 = shadowPoint(p8, stx, sty);

        Draw.z(Layer.flyingUnitLow + 1f);
        float sa = Pal.shadow.a * 0.5f;
        drawShadow(sp1, sp2, sp4, sp3, sa);
        drawShadow(sp1, sp3, sp7, sp5, sa);
        drawShadow(sp1, sp2, sp6, sp5, sa);
        drawShadow(sp2, sp4, sp8, sp6, sa);
        drawShadow(sp3, sp4, sp8, sp7, sa);
        drawShadow(sp5, sp6, sp8, sp7, sa);

        Draw.z(Layer.light);
        Color c = Color.white.cpy().lerp(Color.red, b.fin(Interp.pow5In));
        int faces = 0;
        if(shouldRender(dz, true, cx, cy, cz, b, height)){
            drawFace(faceColor(dz, true, c, 1f),
                    p4, p2, p1, p3, cubeRegion, cx, cy, cz, b.fin(Interp.pow10In));
            faces++;
        }
        if(shouldRender(dx, true, cx, cy, cz, b, height)){
            drawFace(faceColor(dx, true, c, 1f),
                    p3, p1, p5, p7, cubeRegion, cx, cy, cz, b.fin(Interp.pow10In));
            faces++;
        }
        if(shouldRender(dy, true, cx, cy, cz, b, height)){
            drawFace(faceColor(dy, true, c, 1f),
                    p2, p6, p5, p1, cubeRegion, cx, cy, cz, b.fin(Interp.pow10In));
            faces++;
        }
        if(faces >= 3) return;
        if(shouldRender(dx, false, cx, cy, cz, b, height)){
            drawFace(faceColor(dx, false, c, 1f),
                    p8, p6, p2, p4, cubeRegion, cx, cy, cz, b.fin(Interp.pow10In));
            faces++;
        }
        if(faces >= 3) return;
        if(shouldRender(dy, false, cx, cy, cz, b, height)){
            drawFace(faceColor(dy, false, c, 1f),
                    p7, p3, p4, p8, cubeRegion, cx, cy, cz, b.fin(Interp.pow10In));
            faces++;
        }
        if(faces >= 3) return;
        if(shouldRender(dz, false, cx, cy, cz, b, height)){
            drawFace(faceColor(dz, false, c, 1f),
                    p7, p5, p6, p8, cubeRegion, cx, cy, cz, b.fin(Interp.pow10In));
        }
        Draw.color();
    }

    public Vec3 cubePoint(int num, Bullet b, float height, Vec3 dx, Vec3 dy, Vec3 dz) {
        float mx = num % 2 == 0 ? -1 : 1;
        float my = num % 4 == 3 || num % 4 == 0 ? -1 : 1;
        float mz = num % 8 > 4 || num % 8 == 0 ? -1 : 1;
        return new Vec3(b.x + mx * dx.x + my * dy.x + mz * dz.x,
                b.y + mx * dx.y + my * dy.y + mz * dz.y,
                mx * dx.z + my * dy.z + mz * dz.z + height);
    }
    public float visualX(Vec3 p, float cx, float cz){
        return (cx / cz - p.x / p.z) / (1 / cz - 1 / p.z);
    }
    public float visualY(Vec3 p, float cy, float cz){
        return (cy / cz - p.y / p.z) / (1 / cz - 1 / p.z);
    }
    public Vec2 shadowPoint(Vec3 p, float tx, float ty){
        return new Vec2(p.x + tx * p.z, p.y + ty * p.z);
    }
    public boolean shouldRender(Vec3 d, boolean posi, float cx, float cy, float cz, Bullet b, float height){
        float m = posi ? 1 : -1;
        float vx = cx - b.x - d.x * m;
        float vy = cy - b.y - d.y * m;
        float vz = cz - height - d.z * m;
        return vx * d.x * m + vy * d.y * m + vz * d.z * m > 0;
    }
    public float faceColor(Vec3 d, boolean posi, Color c, float mul){
        return c.cpy().lerp(Color.black, mul * (((posi ? 1 : -1) * d.z / d.len()) * -0.5f + 0.5f)).toFloatBits();
    }
    public void drawFace(float c, Vec3 p1, Vec3 p2, Vec3 p3, Vec3 p4, TextureRegion region, float cx, float cy, float cz, float prog){
        Draw.quad(region, visualX(p1, cx, cz), visualY(p1, cy, cz), c,
                visualX(p2, cx, cz), visualY(p2, cy, cz), c,
                visualX(p3, cx, cz), visualY(p3, cy, cz), c,
                visualX(p4, cx, cz), visualY(p4, cy, cz), c);
        Draw.blend(Blending.additive);
        float c2 = Color.red.cpy().lerp(Color.white, prog * 0.75f).a(prog * 0.9f).toFloatBits();
        Fill.quad(visualX(p1, cx, cz), visualY(p1, cy, cz), c2,
                visualX(p2, cx, cz), visualY(p2, cy, cz), c2,
                visualX(p3, cx, cz), visualY(p3, cy, cz), c2,
                visualX(p4, cx, cz), visualY(p4, cy, cz), c2);
        Draw.blend();
        Draw.color();
    }
    public void drawShadow(Vec2 sp1, Vec2 sp2, Vec2 sp3, Vec2 sp4, float alpha){
        float c = Pal.shadow.cpy().a(alpha).toFloatBits();
        Fill.quad(sp1.x, sp1.y, c, sp2.x, sp2.y, c, sp3.x, sp3.y, c, sp4.x, sp4.y, c);
    }
    public void testLine(Vec3 d, Bullet b, float height, float cx, float cy, float cz){
        float len = 10 * tilesize;
        Lines.line(visualX(new Vec3(b.x, b.y, height), cx, cz),
                visualY(new Vec3(b.x, b.y, height), cy, cz),
                visualX(new Vec3(b.x + d.x * len, b.y + d.y * len, height + d.z * len), cx, cz),
                visualY(new Vec3(b.x + d.x * len, b.y + d.y * len, height + d.z * len), cy, cz));
    };
}
