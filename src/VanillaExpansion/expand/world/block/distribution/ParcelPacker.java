package VanillaExpansion.expand.world.block.distribution;

import arc.Core;
import arc.graphics.g2d.*;
import arc.struct.Seq;
import arc.util.io.*;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.ui.Bar;
import static mindustry.Vars.content;

public class ParcelPacker extends CableCarTrack {

    public int itemsPerParcel = 40;
    public int maxBuffer = 40;

    public ParcelPacker(String name) {
        super(name);
        basketTextureName = "cable-car-track";
        hasItems = true;
        itemCapacity = maxBuffer;
        configurable = true;
    }

    @Override public void setBars() {
        super.setBars();
        addBar("buffer", e -> e instanceof ParcelPackerBuild pb
                ? new Bar(() -> Core.bundle.format("bar.items", pb.items.total(), pb.block.itemCapacity),
                () -> Pal.items, () -> (float) pb.items.total() / pb.block.itemCapacity)
                : null);
    }

    public class ParcelPackerBuild extends CableCarBuild {
        public float timer;

        @Override public boolean acceptItem(Building source, Item item) {
            if (items.total() >= itemCapacity) return false;
            return true;
        }

        @Override public void updateTile() {
            super.updateTile();
            if (items.total() <= 0) return;
            timer += delta();
            if (timer < 60f) return;
            timer = 0f;
            if (items.total() <= 0) return;

            CableParcel parcel = new CableParcel(null);
            int want = Math.min(itemsPerParcel, items.total());
            for (Item item : content.items()) {
                if (want <= 0) break;
                int have = items.get(item);
                if (have <= 0) continue;

                int amt = Math.min(want, have);
                items.remove(item, amt);
                parcel.add(item, amt);
                want -= amt;
            }

            if (parcel.isEmpty()) return;

            Seq<CableCarTrack.CableCarBuild> route = CableRouter.findPath(this, parcel);
            if (route == null || route.size == 0) {
                for (Item item : content.items()) {
                    int amt = parcel.items.get(item);
                    if (amt > 0) {
                        items.add(item, amt);
                        parcel.items.remove(item, amt);
                    }
                }
                return;
            }
            parcel.destinationId = route.get(route.size - 1).id;
            parcel.sourceId = id;
            parcel.route = route;
            parcel.routeIndex = 0;
            parcel.currentNode = this;
            parcel.nextNode = route.size > 1 ? route.get(1) : null;
            ParcelNetwork.INSTANCE.add(parcel);
        }

        @Override public void drawSelect() {
            super.drawSelect();
        }

        @Override public void write(Writes write) {
            super.write(write);
        }
        @Override public void read(Reads read, byte revision) {
            super.read(read, revision);
        }
    }
}