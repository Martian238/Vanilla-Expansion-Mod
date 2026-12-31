package VanillaExpansion.expand.abilities;
import VanillaExpansion.content.CustomItem;
import VanillaExpansion.expand.abilities.Hotbar.GreatswordModule;
import VanillaExpansion.expand.abilities.Hotbar.HotbarItemModule;
import VanillaExpansion.expand.ui.HotbarUI;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Groups;
import mindustry.gen.Unit;
import mindustry.net.NetConnection;
import mindustry.net.Packet;
import mindustry.type.Item;
import mindustry.type.StatusEffect;
import java.util.ArrayList;
import java.util.List;
public class HotbarAbility extends Ability {
    private HotbarWeaponSlot pooledSlot = new HotbarWeaponSlot();
    private HotbarWeaponSlot itemSlot;
    private float speedMul = 1f;
    private float bonusHealth = 0f;
    private StatusEffect bonusStatus = null;
    private float appliedData = Float.NaN;
    private Item activeItem;
    private final List<HotbarItemModule> modules = new ArrayList<>();
    private HotbarItemModule activeModule;
    public HotbarAbility(){
        registerModule(new GreatswordModule());
    }
    public void registerModule(HotbarItemModule module){
        if(module != null){
            modules.add(module);
        }
    }
    public HotbarWeaponSlot getActiveSlot(){
        return itemSlot;
    }
    public float getSpeedMul(){
        return speedMul;
    }
    public float getBonusHealth(){
        return bonusHealth;
    }
    public StatusEffect getBonusStatus(){
        return bonusStatus;
    }
    @Override
    public HotbarAbility copy(){
        HotbarAbility out = (HotbarAbility)super.copy();
        out.pooledSlot = new HotbarWeaponSlot();
        out.itemSlot = null;
        out.activeItem = null;
        out.appliedData = Float.NaN;
        out.speedMul = 1f;
        out.bonusHealth = 0f;
        out.bonusStatus = null;
        out.data = 0f;
        if(activeModule != null){
            for(HotbarItemModule m : out.modules){
                if(m.getClass() == activeModule.getClass()){
                    activeModule.copyTo(m);
                    out.activeModule = m;
                    break;
                }
            }
        }
        return out;
    }
    @Override
    public void update(Unit unit){
        if(unit == null){
            return;
        }
        if(!Vars.headless){
            syncSelectionFromUI(unit);
        }
        float encoded = Float.isNaN(data) || Float.isInfinite(data) ? 0f : data;
        if(encoded != appliedData){
            switchItem(unit, encoded);
        }
        if(activeModule != null){
            activeModule.update(unit);
        }else if(itemSlot != null && itemSlot.bullet != null){
            itemSlot.updateTimers();
            if(unit.isShooting() && itemSlot.readyToShoot(unit)){
                itemSlot.tryShoot(unit, unit.aimX, unit.aimY);
            }
        }
    }
    private void syncSelectionFromUI(Unit unit){
        HotbarUI ui = HotbarUI.instance;
        if(ui == null || Vars.player == null || Vars.player.unit() != unit){
            return;
        }
        Item selected = ui.getItem(ui.getSelected());
        float encoded = encodeItem(selected);
        if(encoded == data){
            return;
        }
        data = encoded;
        if(Vars.net.active() && !Vars.net.server()){
            HotbarSelectPacket p = new HotbarSelectPacket();
            p.unitId = unit.id;
            p.itemId = selected == null ? -1 : selected.id;
            Vars.net.send(p, true);
        }
    }
    private static float encodeItem(Item item){
        return item == null ? 0f : item.id + 1f;
    }
    private static Item decodeItem(float encoded){
        if(Float.isNaN(encoded) || Float.isInfinite(encoded)){
            return null;
        }
        int code = (int)encoded;
        if(code <= 0){
            return null;
        }
        int id = code - 1;
        var items = Vars.content.items();
        return id >= 0 && id < items.size ? items.get(id) : null;
    }
    private void switchItem(Unit unit, float encoded){
        revoke(unit);
        appliedData = encoded;
        Item item = decodeItem(encoded);
        if(item instanceof CustomItem ci){
            apply(unit, ci);
        }
    }
    private void revoke(Unit unit){
        if(speedMul != 1f){
            unit.speedMultiplier(unit.speedMultiplier() / speedMul);
            speedMul = 1f;
        }
        if(bonusHealth > 0f){
            unit.maxHealth = Math.max(1f, unit.maxHealth - bonusHealth);
            unit.health = Math.min(unit.health, unit.maxHealth);
            bonusHealth = 0f;
        }
        if(bonusStatus != null){
            unit.unapply(bonusStatus);
            bonusStatus = null;
        }
        if(activeModule != null){
            activeModule.revoke(unit);
            activeModule = null;
        }
        itemSlot = null;
        activeItem = null;
    }
    private void apply(Unit unit, CustomItem ci){
        activeItem = ci;
        if(ci.bonusHealth > 0f){
            bonusHealth = ci.bonusHealth;
            unit.maxHealth += bonusHealth;
            unit.health += bonusHealth;
        }
        if(ci.bonusSpeedMul != 1f){
            speedMul = ci.bonusSpeedMul;
            unit.speedMultiplier(unit.speedMultiplier() * speedMul);
        }
        if(ci.bonusStatus != null){
            bonusStatus = ci.bonusStatus;
            unit.apply(bonusStatus, ci.bonusStatusDuration);
        }
        for(HotbarItemModule module : modules){
            if(module.supports(ci)){
                activeModule = module;
                module.apply(unit, ci);
                return;
            }
        }
        if(ci.weaponBullet != null){
            pooledSlot.bullet = ci.weaponBullet;
            pooledSlot.reload = ci.weaponReload;
            pooledSlot.fromCenter = ci.weaponShootMode == 0;
            pooledSlot.alongAim = ci.weaponShootMode == 1;
            pooledSlot.shootX = ci.weaponShootX;
            pooledSlot.shootY = ci.weaponShootY;
            pooledSlot.recoil = ci.weaponRecoil;
            pooledSlot.shake = ci.weaponShake;
            pooledSlot.reloadTimer = 0f;
            pooledSlot.heatTimer = 0f;
            pooledSlot.warmupTimer = 0f;
            itemSlot = pooledSlot;
        }
    }
    public boolean requestSkill(Unit unit, int skillIndex, float aimX, float aimY){
        return activeModule != null && activeModule.requestSkill(unit, skillIndex, aimX, aimY);
    }
    public boolean performSkill(Unit unit, int skillIndex, float aimX, float aimY){
        return activeModule != null && activeModule.performSkill(unit, skillIndex, aimX, aimY);
    }
    public void displaySkill(Unit unit, int skillIndex, float aimX, float aimY){
        if(activeModule != null){
            activeModule.displaySkill(unit, skillIndex, aimX, aimY);
        }
    }
    @Override
    public void draw(Unit unit){
        if(Vars.headless || activeModule == null){
            return;
        }
        activeModule.draw(unit);
    }
    public static HotbarAbility find(Unit unit){
        if(unit == null || unit.abilities == null){
            return null;
        }
        for(Ability ability : unit.abilities){
            if(ability instanceof HotbarAbility hotbar){
                return hotbar;
            }
        }
        return null;
    }
    private static boolean finite(float value){
        return !Float.isNaN(value) && !Float.isInfinite(value);
    }
    public static class HotbarSelectPacket extends Packet {
        public int unitId;
        public int itemId;
        @Override
        public void write(Writes w){
            w.i(unitId);
            w.i(itemId);
        }
        @Override
        public void read(Reads r){
            unitId = r.i();
            itemId = r.i();
        }
        @Override
        public void handleServer(NetConnection con){
            Unit unit = Groups.unit.getByID(unitId);
            if(unit == null || unit.dead() || con.player == null || con.player.unit() != unit){
                return;
            }
            HotbarAbility ability = find(unit);
            if(ability == null){
                return;
            }
            Item item = null;
            if(itemId >= 0){
                var items = Vars.content.items();
                if(itemId >= items.size){
                    return;
                }
                item = items.get(itemId);
                if(!(item instanceof CustomItem)){
                    return;
                }
            }
            float encoded = encodeItem(item);
            ability.data = encoded;
            ability.switchItem(unit, encoded);
        }
    }
    public static class HotbarSkillRequestPacket extends Packet {
        public int unitId;
        public int skillIndex;
        public float aimX, aimY;
        @Override
        public void write(Writes w){
            w.i(unitId);
            w.i(skillIndex);
            w.f(aimX);
            w.f(aimY);
        }
        @Override
        public void read(Reads r){
            unitId = r.i();
            skillIndex = r.i();
            aimX = r.f();
            aimY = r.f();
        }
        @Override
        public void handleServer(NetConnection con){
            Unit unit = Groups.unit.getByID(unitId);
            if(unit == null || unit.dead() || con.player == null || con.player.unit() != unit){
                return;
            }
            if(!finite(aimX) || !finite(aimY)){
                return;
            }
            HotbarAbility ability = find(unit);
            if(ability != null){
                ability.performSkill(unit, skillIndex, aimX, aimY);
            }
        }
    }
    public static class HotbarSkillVisualPacket extends Packet {
        public int unitId;
        public int skillIndex;
        public float aimX, aimY;
        @Override
        public void write(Writes w){
            w.i(unitId);
            w.i(skillIndex);
            w.f(aimX);
            w.f(aimY);
        }
        @Override
        public void read(Reads r){
            unitId = r.i();
            skillIndex = r.i();
            aimX = r.f();
            aimY = r.f();
        }
        @Override
        public void handleClient(){
            if(!finite(aimX) || !finite(aimY)){
                return;
            }
            Unit unit = Groups.unit.getByID(unitId);
            HotbarAbility ability = find(unit);
            if(ability != null){
                ability.displaySkill(unit, skillIndex, aimX, aimY);
            }
        }
    }
}
