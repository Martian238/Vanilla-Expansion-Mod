package VanillaExpansion.expand.effects;

import VanillaExpansion.content.CustomFx;
import arc.graphics.Color;
import arc.util.Nullable;
import mindustry.content.Fx;
import mindustry.entities.Effect;
import mindustry.graphics.Pal;

public class SkyLightningNewEffect extends Effect {
    public SkyLightningNewEffect(){}
    public @Nullable Color colorOuter = null;
    public boolean shootMortar = false;
    @Override
    public void create(float x, float y, float rotation, Color color, Object data) {
        Color c =colorOuter == null ? color : colorOuter;
        if(shootMortar){
            CustomFx.mortarShoot.at(x, y + 18.25f, 90, c);
            Fx.dynamicExplosion.at(x, y + 18.25f, 1);
            Fx.drillSteam.at(x, y + 18.25f, 90);
        }else CustomFx.skyLightning.at(x, y, 90, c, data);
    }
}
