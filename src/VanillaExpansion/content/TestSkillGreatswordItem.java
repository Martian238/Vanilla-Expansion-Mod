package VanillaExpansion.content;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Lines;
import arc.math.Mathf;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
public class TestSkillGreatswordItem extends GreatswordItem {
    public float emberDamage = 45f;
    public float emberRadius = 72f;
    public float emberBurnDuration = 180f;
    public Effect emberBurstEffect;
    public TestSkillGreatswordItem(String name, Color color){
        super(name, color);
        swordDamage = 78f;
        swordRange = 64f;
        swordArc = 150f;
        swordSwingTime = 19f;
        swordCooldown = 34f;
        swordKnockback = 6f;
        swordTrailWidth = 18f;
        swordTrailColor = Color.valueOf("ffb45a");
        swordTrailFade = 9f;
        Color hot = Color.valueOf("ffd27a");
        Color cool = Color.valueOf("ff5b2e");
        emberBurstEffect = new Effect(28f, 110f, e -> {
            Draw.z(Layer.effect);
            Draw.color(hot, cool, e.fin());
            Lines.stroke(3f * e.fout());
            Lines.circle(e.x, e.y, 12f + 42f * e.fin());
            Drawf.light(e.x, e.y, 20f + 52f * e.fin(), hot, 0.7f * e.fout());
        });
        addSkill(new GreatswordSkill(){
            @Override
            public String name(){
                return "ember-burst";
            }
            @Override
            public float cooldown(){
                return GreatswordSkill.super.cooldown();
            }
            @Override
            public boolean canCast(Unit unit, GreatswordItem sword, float aimX, float aimY){
                if(unit == null || sword == null
                        || Float.isNaN(aimX) || Float.isInfinite(aimX)
                        || Float.isNaN(aimY) || Float.isInfinite(aimY)){
                    return false;
                }
                float range = sword.swordRange * 4f;
                return Mathf.dst2(unit.x, unit.y, aimX, aimY) <= range * range;
            }
            @Override
            public void cast(Unit unit, GreatswordItem sword, float aimX, float aimY){
                float searchRadius = emberRadius + 64f;
                Units.nearbyEnemies(unit.team, aimX, aimY, searchRadius, target -> {
                    float radius = emberRadius + target.hitSize() * 0.5f;
                    if(target.dead() || target.health <= 0f || Mathf.dst2(target.x, target.y, aimX, aimY) > radius * radius){
                        return;
                    }
                    target.damage(emberDamage * unit.damageMultiplier());
                    target.apply(StatusEffects.burning, emberBurnDuration);
                    float dx = target.x - aimX;
                    float dy = target.y - aimY;
                    float len = Math.max(Mathf.sqrt(dx * dx + dy * dy), 0.001f);
                    target.vel.x += dx / len * 2f;
                    target.vel.y += dy / len * 2f;
                });
            }
            @Override
            public void displayCast(Unit unit, GreatswordItem sword, float aimX, float aimY){
                emberBurstEffect.at(aimX, aimY, 0f);
            }
        });
    }
}
