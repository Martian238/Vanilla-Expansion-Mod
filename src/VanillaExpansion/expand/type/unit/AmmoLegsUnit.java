package VanillaExpansion.expand.type.unit;

import VanillaExpansion.EntityRegister;
import VanillaExpansion.VESettings;
import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.math.Mathf;
import arc.scene.ui.layout.Table;
import arc.util.Log;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.gen.LegsUnit;
import mindustry.graphics.Layer;
import mindustry.type.Item;
import mindustry.type.Liquid;
import mindustry.world.blocks.distribution.StackConveyor;
import mindustry.world.blocks.liquid.LiquidRouter;
import mindustry.world.blocks.power.Battery;
import mindustry.world.blocks.production.Drill;
import mindustry.world.blocks.production.Pump;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.blocks.storage.StorageBlock;

import static mindustry.Vars.headless;
import static mindustry.Vars.player;

public class AmmoLegsUnit extends LegsUnit {


    public float ammoAmount = 0;
    public boolean initialized = false;
    public float displayTimer = 0;

    public AmmoUnitType typeAmmo(){
        if(type instanceof AmmoUnitType a){
            return a;
        }else return null;
    }
    public float maxAmmo(){
        return typeAmmo().maxAmmo;
    }
    public int ammoType(){
        return typeAmmo().ammoType;
    }
    public Item ammoItem(){
        return typeAmmo().ammoItem;
    }
    public Liquid ammoLiquid(){
        return typeAmmo().ammoLiquid;
    }
    public void resetDisplayTimer(){
        displayTimer = typeAmmo().changeDisplayTime;
    }

    @Override
    public void update(){
        super.update();
        if(typeAmmo() == null) return;
        if(!initialized){
            ammoAmount = typeAmmo().defaultAmmoAmount >= 0 ? Math.min(typeAmmo().defaultAmmoAmount, maxAmmo()) : maxAmmo();
            initialized = true;
        }
        if(displayTimer > 0) displayTimer -= Time.delta;
        if(ammoAmount < maxAmmo()){
            if(ammoType() == 0 && typeAmmo().holdItemSupply && stack() != null && stack().item == ammoItem() && stack().amount > 0){
                ammoAmount += 1f;
                stack().amount -= 1;
                resetDisplayTimer();
            }
            if(tileOn().build != null) {
                if(ammoType() == 0) {
                    if (tileOn().build instanceof StorageBlock.StorageBuild s) {
                        if(s.linkedCore != null){
                            if (s.core().items.has(ammoItem())) {
                                ammoAmount += 1f;
                                s.core().items.remove(ammoItem(), 1);
                                resetDisplayTimer();
                            }
                        }else if (s.items.has(ammoItem())) {
                            ammoAmount += 1f;
                            s.items.remove(ammoItem(), 1);
                            resetDisplayTimer();
                        }
                    }
                    if (tileOn().build instanceof CoreBlock.CoreBuild s) {
                        if (s.core().items.has(ammoItem())) {
                            ammoAmount += 1f;
                            s.core().items.remove(ammoItem(), 1);
                            resetDisplayTimer();
                        }
                    }
                    if (tileOn().build instanceof Drill.DrillBuild s) {
                        if (s.items.has(ammoItem())) {
                            ammoAmount += 1f;
                            s.items.remove(ammoItem(), 1);
                            resetDisplayTimer();
                        }
                    }
                    if (tileOn().build instanceof StackConveyor.StackConveyorBuild s) {
                        if (s.items.has(ammoItem())) {
                            ammoAmount += 1f;
                            s.items.remove(ammoItem(), 1);
                            resetDisplayTimer();
                        }
                    }
                }
                if(ammoType() == 1) {
                    if (tileOn().build instanceof LiquidRouter.LiquidRouterBuild l){
                        if (l.liquids.get(ammoLiquid()) > 0) {
                            float amount = Math.min(maxAmmo() - ammoAmount,
                                    Math.max(l.liquids.get(ammoLiquid()), Time.delta));
                            ammoAmount += amount;
                            l.liquids.remove(ammoLiquid(), amount);
                            resetDisplayTimer();
                        }
                    }
                    if (tileOn().build instanceof Pump.PumpBuild l) {
                        if (l.liquids.get(ammoLiquid()) > 0) {
                            float amount = Math.min(maxAmmo() - ammoAmount,
                                    Math.max(l.liquids.get(ammoLiquid()), Time.delta));
                            ammoAmount += amount;
                            l.liquids.remove(ammoLiquid(), amount);
                            resetDisplayTimer();
                        }
                    }
                }
                if (ammoType() == 2 && tileOn().build instanceof Battery.BatteryBuild b) {
                    if(b.power.graph.getBatteryStored() > 0){
                        float amount = Math.min(maxAmmo() - ammoAmount,
                                Math.max(b.power.graph.getBatteryStored(), Time.delta));
                        ammoAmount += amount;
                        b.power.graph.useBatteries(amount);
                        resetDisplayTimer();
                    }
                }
            }
        }
    }

    @Override
    public void draw(){
        super.draw();
        if(headless || !typeAmmo().showAmmoBar || team != player.team() || (!isShooting() && !isPlayer() && displayTimer <= 0) || !Vars.ui.hudfrag.shown()) return;
        Draw.z(Layer.overlayUI);
        float a = typeAmmo().ammoBarAlpha * (isShooting() || isPlayer() ? 1f : Mathf.clamp(displayTimer / 60f)) * Core.settings.getFloat("ve-unit-ammo-bar-alpha");
        Draw.color(typeAmmo().ammoBarColorBase);
        Draw.alpha(a);
        Fill.rect(x, y + typeAmmo().ammoBarOffset, typeAmmo().ammoBarWidth + typeAmmo().ammoBarFrameThickness * 2, typeAmmo().ammoBarHeight + typeAmmo().ammoBarFrameThickness * 2);
        Draw.color(typeAmmo().ammoBarColor);
        Draw.alpha(a);
        float percent = ammoAmount / maxAmmo();
        Fill.rect(x - (typeAmmo().ammoBarWidth / 2) * (1 - percent), y + typeAmmo().ammoBarOffset, typeAmmo().ammoBarWidth * percent, typeAmmo().ammoBarHeight);
        Draw.color();
        Draw.alpha(1f);
    }

    @Override
    public int classId() {
        return EntityRegister.getID(getClass());
    }

    @Override
    public void write(Writes write){
        super.write(write);
        write.f(ammoAmount);
        write.bool(initialized);
    }

    @Override
    public void read(Reads read){
        super.read(read);
        ammoAmount = read.f();
        initialized = read.bool();
    }

    public void display(Table table) {
        typeAmmo().display(this, table);
    }
}
