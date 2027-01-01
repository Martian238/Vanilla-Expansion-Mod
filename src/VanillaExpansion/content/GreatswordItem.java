package VanillaExpansion.content;
import arc.audio.Sound;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.math.Rand;
import arc.util.Tmp;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.entities.Effect;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;
import mindustry.type.StatusEffect;
public class GreatswordItem extends CustomItem {
    //普通扫击伤害
    public float swordDamage = 55f;
    //剑刃触及的半径
    public float swordRange = 1358f;//test
    //扫击扫过的总角度
    public float swordArc = 135f;
    //反向蓄力时长
    public float swordWindupTime = 8f;
    //蓄力时反方向拉开的弧度
    public float swordWindupArc = 30f;
    //挥击速度曲线
    public float swordSwingCurve = 1f;
    //挥击阶段的有效伤害时长
    public float swordSwingTime = 16f;
    //从本次挥击(蓄力开始)计算的冷却,尽量不要小于:蓄力+动作+拖尾淡出之和
    public float swordCooldown = 28f;
    //命中时顺带施加给目标的击退速度
    public float swordKnockback = 4f;
    //命中时施加的状态
    public StatusEffect swordStatus = null;
    public float swordStatusDuration = 60f;
    public float swordStatusChance = 1f;
    //拖尾头部最大宽度
    public float swordTrailWidth = 1308f;//test
    //拖尾颜色
    public Color swordTrailColor = Color.valueOf("b7e7ff");
    public float swordTrailAlpha = 0.85f;
    //终点淡出时长
    public float swordTrailFade = 17f;
    //拖尾网格的环向分段数(MAX=32)
    public int swordTrailSegments = 24;
    //拖尾宽度渐变
    public float swordTrailWidthStart = 0.10f;
    //拖尾宽度渐变：终点（头部）宽度占外沿的比例增量，blend = start + end * pow(along, pow)
    public float swordTrailWidthEnd = 0.90f;
    //拖尾宽度渐变：宽度沿轨迹方向的幂次曲线指数，越大宽度越集中在头部
    public float swordTrailWidthPow = 0.65f;
    public final Seq<GreatswordSkill> skills = new Seq<>();
    //挥动音效
    public Sound swingSound;
    //命中音效
    public Sound hitSound;
    //命中特效
    public Effect hitSparkEffect;
    public GreatswordItem(String name, Color color){
        super(name, color);
        if(!Vars.headless){//绝命赤石内嵌
            swingSound = Vars.tree.loadSound("SwingingTheGreatsword");
            hitSound = Vars.tree.loadSound("GreatswordHit");
        }
        hitSparkEffect = new Effect(30f, 120f, e -> {
            if(Vars.headless) return;
            Object data = e.data();
            if(!(data instanceof Unit targetUnit)) return;
            if(targetUnit.type == null || targetUnit.type.region == null) return;
            TextureRegion region = targetUnit.type.region;
            int regionW = region.width;
            int regionH = region.height;
            if(regionW <= 0 || regionH <= 0) return;

            int pieceW = 8, pieceH = 8;        //每个小块在原贴图上的像素大小
            int piecesPerFragment = 6;         //每个不规则碎片包含的小块数量
            int count = 10;                    //碎片总数
            for(int i = 0; i < count; i++){
                Rand r = new Rand();
                r.setSeed(e.id * 1000L + i);
                //击退方向
                float ang = e.rotation + r.random(-50f, 50f);
                float totalDist = r.random(8f, 24f) * 16f;
                float progress = e.fin();
                float currentDist = totalDist * progress;
                Tmp.v1.trns(ang, currentDist);
                float fx = e.x + Tmp.v1.x;
                float fy = e.y + Tmp.v1.y;
                Draw.z(Layer.debris);
                Draw.alpha(e.fout());
                Draw.color(Color.white);
                for(int p = 0; p < piecesPerFragment; p++){
                    Rand pr = new Rand();
                    pr.setSeed(e.id * 10000L + i * 100L + p);
                    int sx = (int) pr.random(0, Math.max(1, regionW - pieceW));
                    int sy = (int) pr.random(0, Math.max(1, regionH - pieceH));
                    TextureRegion piece = new TextureRegion(region, sx, sy, pieceW, pieceH);
                    float pAng = p * (360f / piecesPerFragment) + pr.random(40f);
                    float pDist = pr.random(2f, 7f);
                    Tmp.v2.trns(pAng, pDist);
                    float pSize = pr.random(4f, 9f);
                    float pRot = pr.random(360f);
                    Draw.rect(piece, fx + Tmp.v2.x, fy + Tmp.v2.y, pSize, pSize, pRot);
                }
                Draw.color();
            }
        });
    }
    public GreatswordItem addSkill(GreatswordSkill skill){
        if(skill != null){skills.add(skill);}return this;
    }
    public boolean canHit(Unit unit, Unit target){
        return target != null && target != unit && target.team != unit.team
                && target.isValid() && target.health > 0f && !target.dead();
    }
    public void onSwingStart(Unit unit){
        if(!Vars.headless && swingSound != null){
            swingSound.at(unit.x, unit.y, 1f, 1f);
        }
    }
    public void onSweepHit(Unit unit, Unit target){
        if(!Vars.headless){
            if(hitSound != null){
                hitSound.at(target.x, target.y, 1f, 1f);
            }
            if(hitSparkEffect != null){
                float angle = Mathf.angle(target.x - unit.x, target.y - unit.y);
                hitSparkEffect.at(target.x, target.y, angle, target);
            }
        }
    }
    public void onSwingEnd(Unit unit){
    }
}