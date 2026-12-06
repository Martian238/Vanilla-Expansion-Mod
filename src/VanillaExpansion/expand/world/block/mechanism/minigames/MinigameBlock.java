package VanillaExpansion.expand.world.block.mechanism.minigames;

import VanillaExpansion.content.VEJSPlanets;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.type.Category;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.meta.BuildVisibility;
import mindustry.world.meta.Env;

import static mindustry.Vars.state;

//仅用于瓜星小游戏的特殊建筑
//gameOnly为false后可作为常规逻辑方块在战役中应用，留给附属模组
public class MinigameBlock extends Block {
    public MinigameBlock(String name) {
        super(name);
        update = true;
        envEnabled = Env.any;
        category = Category.logic;
        placeableLiquid = true;
        noUpdateDisabled = false;
        drawDisabled = false;
    }

    public boolean gameOnly = true;
    public boolean sitrullus = true;

    @Override
    public void init() {
        super.init();
        if(gameOnly){
            drawTeamOverlay = false;
            destructible = false;
            buildVisibility = BuildVisibility.worldProcessorOnly;
        }
        if(sitrullus){
            shownPlanets = ObjectSet.with(VEJSPlanets.sitrullus);
        }
    }

    public class MinigameBlockBuild extends Building {
        @Override
        public boolean collide(Bullet other){
            return gameOnly || destructible;
        }
        @Override
        public boolean canPickup(){
            return false;
        }
    }
    @Override
    public boolean canBreak(Tile tile){
        return !gameOnly || state.rules.allowEditWorldProcessors || state.rules.editor;
    }
}
