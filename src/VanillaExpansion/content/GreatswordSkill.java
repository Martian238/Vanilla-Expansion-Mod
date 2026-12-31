package VanillaExpansion.content;
import arc.math.Mathf;
import mindustry.gen.Unit;
public interface GreatswordSkill {
    default String name(){
        return getClass().getSimpleName();
    }
    default float cooldown(){
        return 120f;
    }
    default boolean canCast(Unit unit, GreatswordItem sword, float aimX, float aimY){
        if(unit == null || sword == null
                || Float.isNaN(aimX) || Float.isInfinite(aimX)
                || Float.isNaN(aimY) || Float.isInfinite(aimY)){
            return false;
        }
        float range = sword.swordRange * 3f;
        return Mathf.dst2(unit.x, unit.y, aimX, aimY) <= range * range;
    }
    void cast(Unit unit, GreatswordItem sword, float aimX, float aimY);
    default void displayCast(Unit unit, GreatswordItem sword, float aimX, float aimY){
    }
}
