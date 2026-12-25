package VanillaExpansion.expand.effects;

import VanillaExpansion.content.CustomFx;
import arc.graphics.Color;
import arc.util.Nullable;
import mindustry.content.Fx;
import mindustry.entities.Effect;

import static mindustry.Vars.tilesize;

public class SkyLightningNewEffect extends Effect {
    public SkyLightningNewEffect(){}
    public @Nullable Color colorOuter = null;
    public boolean shootMortar = false;
    public float stroke = 2.5f * tilesize;
    public boolean hasLinks = true;
    @Override
    public void create(float x, float y, float rotation, Color color, Object data) {
        Color c = colorOuter == null ? color : colorOuter;
        if(shootMortar){
            CustomFx.mortarShoot.at(x, y + 18.25f, 90, c);
            Fx.dynamicExplosion.at(x, y + 18.25f, 1);
            Fx.drillSteam.at(x, y + 18.25f, 90);
        }else CustomFx.skyLightning.at(x, y, 90, c, new SkyLightningData(stroke, hasLinks));
    }
    public static class SkyLightningData {
        public float stroke;
        public boolean links;
        public SkyLightningData(float stroke, boolean links){
            this.stroke = stroke;
            this.links = links;
        }
    }
}
