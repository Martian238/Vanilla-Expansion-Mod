package VanillaExpansion.expand.parts;

import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Time;
import arc.util.Tmp;
import mindustry.entities.part.DrawPart;
import mindustry.graphics.Layer;

import static mindustry.Vars.state;

public class DarkOrbPart extends DrawPart {
    public DarkOrbPart() {}

    public float x = 0;
    public float y = 0;
    public float moveX = 0;
    public float moveY = 0;
    public PartProgress progress = PartProgress.warmup;
    public PartProgress randomProgress = PartProgress.life;
    public float radius = 12.5f;
    public float radiusChange = 0;
    public float shakeScl = 0.5f;
    public float shakeMag = -1;
    public float randomMag = -1;
    public float randomStandard = 12.5f;
    public Color color = Color.valueOf("98ffa9");
    public float layer = Layer.effect;
    public float darkLayer = Layer.fogOfWar - 0.9f;
    public boolean clampProgress = true;
    public boolean useProgress = true;
    public boolean useRandomProgress = false;
    public float growX = 0;
    public float growY = 0;
    public PartProgress growProgress = PartProgress.warmup;
    public boolean useGrowProgress = false;

    public class OrbMove {
        public float x, y, r;
        public PartProgress progress;
        public OrbMove(){}
        public OrbMove(float x, float y, float r){
            this.x = x;
            this.y = y;
            this.r = r;
        }
    }
    public Seq<OrbMove> moves = new Seq<>();

    @Override
    public void draw(PartParams params) {
        Draw.color(color);
        Draw.z(layer);
        float ox, oy, or = radius, mx = 0, my = 0, mr = 0;
        if(useProgress) {
            float prog = progress.getClamp(params, clampProgress);
            mx = moveX * prog;
            my = moveY * prog;
            mr = radiusChange * prog;
            if(moves.size > 0){
                for(int i = 0; i < moves.size; i++){
                    var move = moves.get(i);
                    float p = move.progress.getClamp(params, clampProgress);
                    mx += move.x * p;
                    my += move.y * p;
                    mr += move.r * p;
                }
            }
        }
        Tmp.v1.set(mx, my).rotateRadExact((params.rotation - 90) * Mathf.degRad);
        ox = params.x + Tmp.v1.x;
        oy = params.y + Tmp.v1.y;
        or += mr;
        if(or <= 0) return;
        if(randomMag > 0 && !state.isPaused()){
            float mul = useRandomProgress ? randomProgress.getClamp(params, clampProgress) : 1;
            ox += Mathf.range(randomMag) * (or / randomStandard) * mul;
            oy += Mathf.range(randomMag) * (or / randomStandard) * mul;
        }
        if(shakeMag > 0){
            or += shakeMag * Mathf.sin(Time.time / shakeScl);
            or = Math.max(0, or);
        }
        Fill.circle(ox, oy, or);
        Draw.z(darkLayer);
        Draw.color(Color.black);
        float max = 10;
        for(int i = 0; i < max; i++){
            float r = or * 0.7f + or * 0.15f * (i / max);
            float a = Mathf.pow(1f - i / max, 1f);
            Draw.alpha(a);
            Fill.circle(ox, oy, r);
        }
    }
}
