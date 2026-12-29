package VanillaExpansion.expand.abilities;

import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import mindustry.entities.Units;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Unit;
import mindustry.graphics.Layer;

public class LinkLineTestAbility extends Ability {
    public LinkLineTestAbility() {}

    @Override
    public void draw(Unit u){
        Unit t = Units.closest(u.team, u.x, u.y, unit -> unit != u);
        if(t == null) return;
        float dst = Mathf.dst(u.x, u.y, t.x, t.y);
        float dir = Mathf.atan2(t.x - u.x, t.y - u.y) * Mathf.radiansToDegrees;
        float midX = (t.x + u.x)/2;
        float midY = (t.y + u.y)/2;
        float offset = dst * 1;
        int times = 40;
        Draw.color(u.team.color);
        Draw.z(Layer.effect);
        Fill.circle(u.x, u.y, 2f);
        Fill.circle(t.x, t.y, 2f);
        Lines.stroke(2f);
        Lines.beginLine();
        for(int i = 0; i <= times; i++){
            float a = 180f * i / times;
            float cos = Mathf.cosDeg(a);
            float sin = Mathf.sinDeg(a);
            float x1 = Mathf.cosDeg(dir) * -cos * dst/2 + midX + Mathf.cosDeg(u.rotation) * offset * sin;
            float y1 = Mathf.sinDeg(dir) * -cos * dst/2 + midY + Mathf.sinDeg(u.rotation) * offset * sin;
            float x2 = Mathf.cosDeg(dir) * -cos * dst/2 + midX + Mathf.cosDeg(180f+t.rotation) * offset * sin;
            float y2 = Mathf.sinDeg(dir) * -cos * dst/2 + midY + Mathf.sinDeg(180f+t.rotation) * offset * sin;
            float prog = -cos * 0.5f + 0.5f;
            float x = Mathf.lerp(x1, x2, prog);
            float y = Mathf.lerp(y1, y2, prog);
            Lines.linePoint(x, y);
        }
        Lines.endLine();
        Draw.color();
    }
}
