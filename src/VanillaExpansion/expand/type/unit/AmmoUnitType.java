package VanillaExpansion.expand.type.unit;

import VanillaExpansion.content.VEJSLiquids;
import arc.Core;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.scene.ui.Image;
import arc.scene.ui.layout.Table;
import arc.util.Scaling;
import mindustry.Vars;
import mindustry.ai.types.LogicAI;
import mindustry.content.Blocks;
import mindustry.content.Items;
import mindustry.content.Liquids;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Iconc;
import mindustry.gen.Payloadc;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.type.UnitType;
import mindustry.ui.Bar;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatValue;

import static arc.Core.bundle;
import static mindustry.Vars.iconMed;

public class AmmoUnitType extends UnitType {
    public AmmoUnitType(String name) {
        super(name);
        constructor = AmmoLegsUnit::new;
    }

    public float maxAmmo = 180f * 20;
    public Liquid ammoLiquid = VEJSLiquids.acid;
    public Item ammoItem = Items.graphite;
    public int ammoType = 1; // 0:物品 1:流体 2:电量
    public boolean holdItemSupply = true;
    public boolean showAmmoBar = true;
    public float ammoBarOffset = -8;
    public float ammoBarHeight = 1.5f;
    public float ammoBarWidth = 20;
    public float ammoBarAlpha = 1f;
    public Color ammoBarColorBase = Color.black;
    public Color ammoBarColor = Color.valueOf("f4c55a");
    public float ammoBarFrameThickness = 0.5f;
    public float changeDisplayTime = 240f;
    public float defaultAmmoAmount = -1;

    @Override
    public void setStats(){
        super.setStats();
        switch(ammoType) {
            case 0 -> stats.add(Stat.ammo, ammoItem.localizedName);
            case 1 -> stats.add(Stat.ammo, ammoLiquid.localizedName);
            case 2 -> stats.add(Stat.ammo, bundle.get("bar.power"));
        }
        stats.add(Stat.ammoCapacity, maxAmmo);
    }

    @Override
    public void display(Unit unit, Table table){
        table.table(t -> {
            t.left();
            t.add(new Image(uiIcon)).size(iconMed).scaling(Scaling.fit);
            t.labelWrap(unit.isPlayer() ? unit.getPlayer().coloredName() + "\n[lightgray]" + localizedName : localizedName).left().width(190f).padLeft(5);
        }).growX().left();
        table.row();

        table.table(bars -> {
            bars.defaults().growX().height(20f).pad(4);

            //TODO overlay shields
            bars.add(new Bar("stat.health", Pal.health, unit::healthf).blink(Color.white));
            bars.row();
            if(unit instanceof AmmoLegsUnit au){
                bars.add(new Bar(() -> Core.bundle.format("bar.ammoamount", ammoType == 0 ? ammoItem.localizedName : (ammoType == 1 ? ammoLiquid.localizedName : Core.bundle.get("bar.power")), Mathf.floor(au.ammoAmount), Mathf.floor(maxAmmo)),
                        () -> ammoType == 0 ? ammoItem.color : (ammoType == 1 ? ammoLiquid.barColor() : Pal.powerBar),
                        () -> au.ammoAmount / maxAmmo));
                bars.row();
            }

            for(Ability ability : unit.abilities){
                ability.displayBars(unit, bars);
            }

            if(payloadCapacity > 0 && unit instanceof Payloadc payload){
                bars.add(new Bar("stat.payloadcapacity", Pal.items, () -> payload.payloadUsed() / payloadCapacity));
                bars.row();

                var count = new float[]{-1};
                bars.table().update(t -> {
                    if(count[0] != payload.payloadUsed()){
                        payload.contentInfo(t, 8 * 2, 270);
                        count[0] = payload.payloadUsed();
                    }
                }).growX().left().height(0f).pad(0f);
            }
        }).growX();

        if(unit.controller() instanceof LogicAI ai){
            table.row();
            table.add(Blocks.microProcessor.emoji() + " " + Core.bundle.get("units.processorcontrol")).growX().wrap().left();
            if(ai.controller != null && (Core.settings.getBool("mouseposition") || Core.settings.getBool("position"))){
                table.row();
                table.add("[lightgray](" + ai.controller.tileX() + ", " + ai.controller.tileY() + ")").growX().wrap().left();
            }
            table.row();
            table.label(() -> Iconc.settings + " " + (long)unit.flag + "").color(Color.lightGray).growX().wrap().left();
            if(Vars.net.active() && ai.controller != null && ai.controller.lastAccessed != null){
                table.row();
                table.add(Core.bundle.format("lastaccessed", ai.controller.lastAccessed)).width(260f).wrap().left();
            }
        }else if(Vars.net.active() && unit.lastCommanded != null){
            table.row();
            table.add(Core.bundle.format("lastcommanded", unit.lastCommanded)).width(260f).wrap().left();
        }

        table.row();
    }
}
