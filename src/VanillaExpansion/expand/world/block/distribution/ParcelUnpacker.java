package VanillaExpansion.expand.world.block.distribution;

import arc.Core;
import arc.graphics.g2d.*;
import arc.math.Mathf;
import arc.scene.ui.Slider;
import arc.scene.ui.layout.Table;
import arc.struct.Seq;
import arc.util.io.*;
import mindustry.gen.Building;
import mindustry.graphics.Pal;
import mindustry.type.Item;
import mindustry.type.ItemStack;
import mindustry.ui.Bar;
import mindustry.world.blocks.ItemSelection;
import static mindustry.Vars.content;

public class ParcelUnpacker extends CableCarTrack {

    public int unpackSpeed = 300; // 每帧最多输出多少物品
    //优先级最大值（滑块上限）
    public int maxPriority = 30;
    //物品选择器表格的行列数
    public int selectionRows = 4, selectionColumns = 8;

    public ParcelUnpacker(String name) {
        super(name);
        basketTextureName = "cable-car-track";
        hasItems = true;
        itemCapacity = 60;
        configurable = true;
        saveConfig = true;
        clearOnDoubleTap = true;

        config(Item[].class, (ParcelUnpackerBuild b, Item[] value) -> {
            b.filters.clear();
            if (value != null) {
                for (Item i : value) {
                    if (i != null && !b.filters.contains(i)) b.filters.add(i);
                }
            }
        });
        config(Integer.class, (ParcelUnpackerBuild b, Integer value) -> {
            b.priority = value == null ? 1 : Mathf.clamp(value, 0, maxPriority);
        });
    }

    @Override public void setBars() {
        super.setBars();
        addBar("buffer", e -> e instanceof ParcelUnpackerBuild pb
                ? new Bar(() -> Core.bundle.format("bar.items", pb.items.total(), pb.block.itemCapacity),
                () -> Pal.items, () -> (float) pb.items.total() / pb.block.itemCapacity)
                : null);
    }

    public class ParcelUnpackerBuild extends CableCarBuild {
        public final Seq<Item> filters = new Seq<>();
        public final Seq<CableParcel> incoming = new Seq<>();
        public int priority = 1;
        public float timer;
        public float dumpTimer;

        public boolean acceptsParcel(CableParcel p) {
            if (filters.isEmpty()) return true;
            for (ItemStack st : p.items.toSeq()) if (filters.contains(st.item)) return true;
            return false;
        }

        public boolean isFull() { return items.total() >= itemCapacity; }

        public void toggleFilter(Item item) {
            if (item == null) return;
            if (filters.contains(item)) filters.remove(item);
            else filters.add(item);
            configure(filters.toArray(Item.class));
        }

        @Override public void buildConfiguration(Table table) {
            table.add("接收分类").left().padBottom(6);
            table.row();
            ItemSelection.buildTable(
                    block, table, content.items(),
                    () -> filters.isEmpty() ? null : filters.first(),
                    this::toggleFilter,
                    selectionRows, selectionColumns
            );
            table.row();
            table.image().color(Pal.gray).height(2f).growX().padBottom(4f).row();
            table.table(prio -> {
                prio.add("优先级").left().padRight(2f);
                Slider prioritySlider = new Slider(0, maxPriority, 1, false);
                prioritySlider.setValue(priority);
                prioritySlider.moved(v -> {
                    priority = (int) v;
                    configure(priority);
                });
                prio.add(prioritySlider)
                        .width(selectionColumns * 32f)
                        .height(40f)
                        .padLeft(2f);
                prio.label(() -> String.valueOf(priority)).width(28f).right().padLeft(2f);
            }).growX().row();
        }

        @Override public void updateTile() {
            super.updateTile();
            timer += delta();
            if (timer >= 6f) {
                timer = 0f;
                while (!incoming.isEmpty()) {
                    if (items.total() >= itemCapacity) break;

                    CableParcel p = incoming.first();
                    boolean any = false;
                    for (ItemStack st : p.items.toSeq()) {
                        if (!filters.isEmpty() && !filters.contains(st.item)) continue;
                        int space = itemCapacity - items.total();
                        if (space <= 0) break;
                        int amt = Math.min(st.amount, space);
                        if (amt <= 0) break;
                        items.add(st.item, amt);
                        any = true;
                    }
                    incoming.remove(0);
                    if (!any) break;
                }
            }
            if (items.total() > 0) {
                dumpTimer += unpackSpeed * delta() / 1000f;
                int budget = (int) dumpTimer;
                if (budget > 0) {
                    dumpTimer -= budget;
                    for (Item item : content.items()) {
                        while (budget > 0 && items.get(item) > 0 && dump(item)) budget--;
                        if (budget <= 0) break;
                    }
                }
            }
        }
        public void acceptParcel(CableParcel p) {
            CableParcel copy = new CableParcel(null);
            for (ItemStack st : p.items.toSeq()) {
                if (st.amount > 0) copy.items.add(st.item, st.amount);
            }
            incoming.add(copy);
        }
        @Override public boolean canDump(Building to, Item item) {
            if (to instanceof CableCarTrack.CableCarBuild) return false;
            return super.canDump(to, item);
        }

        @Override public void onRemoved() {
            super.onRemoved();
            discardInvolvedParcels();
        }

        @Override public void onDestroyed() {
            super.onDestroyed();
            discardInvolvedParcels();
        }

        private void discardInvolvedParcels() {
            incoming.clear();

            for (int i = ParcelNetwork.INSTANCE.parcels.size - 1; i >= 0; i--) {
                CableParcel p = ParcelNetwork.INSTANCE.parcels.get(i);
                boolean involves = (p.currentNode == this || p.nextNode == this);
                if (!involves && p.route != null) {
                    for (CableCarTrack.CableCarBuild node : p.route) {
                        if (node == this) { involves = true; break; }
                    }
                }
                if (!involves && p.returnRoute != null) {
                    for (CableCarTrack.CableCarBuild node : p.returnRoute) {
                        if (node == this) { involves = true; break; }
                    }
                }
                if (!involves) continue;

                ParcelNetwork.INSTANCE.parcels.remove(i);
            }
        }

        @Override public void drawSelect() {
            super.drawSelect();
        }

        @Override public void write(Writes write) {
            super.write(write);
            write.i(filters.size);
            for (Item i : filters) write.str(i.name);
            write.i(priority);
        }

        @Override public void read(Reads read, byte revision) {
            super.read(read, revision);
            int n = read.i();
            filters.clear();
            for (int i = 0; i < n; i++) {
                Item it = content.item(read.str());
                if (it != null) filters.add(it);
            }
            priority = revision >= 1 ? Mathf.clamp(read.i(), 0, maxPriority) : 1;
        }

        @Override public byte version() { return 1; }
    }
}