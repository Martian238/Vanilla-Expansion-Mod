package VanillaExpansion.expand.world.block.distribution;

import arc.Core;
import arc.struct.EnumSet;
import arc.struct.Seq;
import arc.util.Nullable;
import mindustry.Vars;
import mindustry.gen.Building;
import mindustry.logic.LAccess;
import mindustry.type.Item;
import mindustry.world.Block;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.meta.BlockFlag;
import mindustry.world.meta.BlockGroup;
import mindustry.world.meta.Env;

import static mindustry.Vars.state;
import static mindustry.world.blocks.storage.StorageBlock.incinerateEffect;

public class StorageExtenderLine extends Block {
    public StorageExtenderLine(String name){
        super(name);
        hasItems = true;
        solid = true;
        update = false;
        sync = true;
        destructible = true;
        separateItemCapacity = true;
        group = BlockGroup.transportation;
        flags = EnumSet.of(BlockFlag.storage);
        allowResupply = true;
        envEnabled = Env.any;
        drawCached = true;
        drawDynamic = false;
        buildType = StorageExtenderLineBuild::new;
    }

    @Override
    public boolean outputsItems(){
        return false;
    }

    public class StorageExtenderLineChild extends Block {
        public StorageExtenderLineChild(String name){
            super(name);
            buildType = StorageExtenderLineChildBuild::new;
        }
        @Override
        public void load(){
            if (Vars.headless) return;
            super.load();
            region = Core.atlas.find("ve-alev-weapon");
        }
        public class StorageExtenderLineChildBuild extends Building {
            public Building owner;
        }
    }
    public class StorageExtenderLineBuild extends Building {
        public @Nullable StorageExtenderCore.StorageExtenderCoreBuild linkedCore;//基段
        public Seq<Building> children;//子方块

        public float getAge(){
            return linkedCore != null ? linkedCore.age : -1;
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            return linkedCore != null && linkedCore.acceptItem(source, item);
        }
        @Override
        public boolean canUnload(){
            return linkedCore != null && linkedCore.canUnload();
        }
        @Override
        public void handleItem(Building source, Item item){
            if(linkedCore != null){
                if(linkedCore.linkIncinerate(source, item)){
                    incinerateEffect(this, source);
                }
                linkedCore.linkNoEffect();
                linkedCore.handleItem(source, item);
            }
        }
        @Override
        public void itemTaken(Item item){
            if(linkedCore != null){
                linkedCore.itemTaken(item);
            }
        }
        @Override
        public int removeStack(Item item, int amount){
            if(linkedCore != null){
                linkedCore.removeStack(item, amount);
            }
            return 0;
        }
        @Override
        public int getMaximumAccepted(Item item){
            return linkedCore != null ? linkedCore.getMaximumAccepted(item) : 0;
        }
        @Override
        public int explosionItemCap(){
            return 0;
        }
        @Override
        public void drawSelect(){
            if(linkedCore != null){
                linkedCore.drawSelect();
            }
        }
        @Override
        public double sense(LAccess sensor){
            if(sensor == LAccess.itemCapacity && linkedCore != null) return linkedCore.sense(sensor);
            return super.sense(sensor);
        }
        @Override
        public boolean canPickup(){
            return false;
        }
        @Override
        public boolean allowDeposit(){
            return linkedCore != null && linkedCore.allowDeposit();
        }
    }
}
