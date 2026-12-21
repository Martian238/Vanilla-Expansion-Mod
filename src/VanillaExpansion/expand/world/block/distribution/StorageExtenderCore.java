package VanillaExpansion.expand.world.block.distribution;

import arc.struct.EnumSet;
import arc.struct.Seq;
import arc.util.Nullable;
import mindustry.gen.Building;
import mindustry.type.Item;
import mindustry.world.Block;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.meta.BlockFlag;
import mindustry.world.meta.BlockGroup;
import mindustry.world.meta.Env;

public class StorageExtenderCore extends Block {
    public StorageExtenderCore(String name) {
        super(name);
        hasItems = true;
        solid = true;
        update = true;
        sync = true;
        destructible = true;
        separateItemCapacity = true;
        group = BlockGroup.transportation;
        flags = EnumSet.of(BlockFlag.storage);
        allowResupply = true;
        envEnabled = Env.any;
        drawCached = true;
        drawDynamic = false;
        buildType = StorageExtenderCoreBuild::new;
    }

    public class StorageExtenderCoreBuild extends Building {
        public @Nullable CoreBlock.CoreBuild linkedCore;//核心
        public @Nullable StorageExtenderCore.StorageExtenderCoreBuild dominantCore;//主导的其他基段
        public Seq<StorageExtenderLine.StorageExtenderLineBuild> linkedLines;
        public float age = -1;

        public boolean otherDominant(StorageExtenderLine.StorageExtenderLineBuild line){
            if(line.linkedCore == null) return false;
            return line.getAge() > age;
        }

        public boolean linkIncinerate(Building source, Item item){
            return false;
        }
        public void linkNoEffect(){

        }
    }

}
