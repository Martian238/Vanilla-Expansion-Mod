package VanillaExpansion.expand.abilities.Hotbar;
import VanillaExpansion.content.CustomItem;
import mindustry.gen.Unit;
public interface HotbarItemModule {
    boolean supports(CustomItem item);
    void apply(Unit unit, CustomItem item);
    void revoke(Unit unit);
    void update(Unit unit);
    void draw(Unit unit);
    void reset();
    void copyTo(HotbarItemModule target);
    boolean requestSkill(Unit unit, int skillIndex, float aimX, float aimY);
    boolean performSkill(Unit unit, int skillIndex, float aimX, float aimY);
    void displaySkill(Unit unit, int skillIndex, float aimX, float aimY);
    CustomItem getActiveItem();
}
