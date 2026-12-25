package VanillaExpansion.expand.abilities;

import VanillaExpansion.VESettings;
import arc.Core;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import mindustry.Vars;
import mindustry.content.Fx;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.world.meta.BlockStatus;

import static mindustry.Vars.*;

public class FlyLaserDrillAbility extends Ability {
    public FlyLaserDrillAbility() {
        display = false;
    }

    public String sprite = "ve-fly-laser-drill-item";
    public float layer = 90.003f;
    public TextureRegion region = new TextureRegion();
    public boolean loaded = false;
    public void load(){
        if(headless) return;
        region = Core.atlas.find(sprite);
        loaded = true;
    }
    @Override
    public void update(Unit u){
        if(headless || !u.mining() || u.team == null) return;
        Item i = u.mineTile() == null ? u.stack().item : u.mineTile().drop();
        if(i == null) return;
        if(Mathf.chanceDelta(0.00165 * state.rules.unitMineSpeed(u.team))){
            Fx.mineBig.at(u.x + Mathf.range(12f), u.y + Mathf.range(12f), 0f, i.color);
        }
    }
    @Override
    public void draw(Unit u){
        if(headless) return;
        drawStatus(u);
        Item i = u.mineTile() == null ? u.stack().item : u.mineTile().drop();
        if(i == null) return;
        if(!loaded){
            load();
        }
        Draw.color(i.color);
        Draw.z(layer);
        Draw.rect(region, u.x, u.y, u.rotation - 90f);
    }
    public void drawStatus(Unit u){
        if(player != null && u.team == player.team()){
            float m = u.hitSize/tilesize > 1 ? 1f : 0.64f;
            float bx = u.x + u.hitSize/2f - 8f*m/2f, by = u.y - u.hitSize/2f + 8f*m/2f;
            Draw.z(91f); Draw.color(Pal.gray); Fill.square(bx, by, 2.5f*m, 45f);
            Draw.color(status(u).color); Fill.square(bx, by, 1.5f*m, 45f); Draw.color();
        }
    }
    public BlockStatus status(Unit u){
        if(u.stack() != null){
            return u.stack().amount >= u.itemCapacity() ? BlockStatus.noOutput : (u.mining() ? BlockStatus.active : BlockStatus.noInput);
        }else{
            return BlockStatus.noInput;
        }
    }
}
