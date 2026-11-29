package VanillaExpansion.expand.world.block.distribution;

import arc.math.geom.Point2;
import arc.struct.Seq;
import arc.util.io.*;
import mindustry.Vars;
import mindustry.type.Item;
import mindustry.type.ItemSeq;
import mindustry.type.ItemStack;
import mindustry.world.Tile;

public class CableParcel {
    public final ItemSeq items = new ItemSeq();
    public Item filter;
    public int destinationId = -1;
    public int sourceId = -1;
    public Object currentNode;
    public Object nextNode;
    public float progress;
    public CableCarTrack.CablePath path;
    public Seq<CableCarTrack.CableCarBuild> route = new Seq<>();
    public int routeIndex = 0;
    public Seq<CableCarTrack.CableCarBuild> returnRoute = new Seq<>();
    public int returnIndex = 0;
    public boolean returning;
    public float waitTimer;
    public final Seq<Point2> pendingRouteTiles = new Seq<>();
    public final Seq<Point2> pendingReturnTiles = new Seq<>();
    public CableParcel() {}
    public CableParcel(Item filter) { this.filter = filter; }
    public int total() {
        int sum = 0;
        for (Item item : Vars.content.items()) sum += items.get(item);
        return sum;
    }
    public boolean isEmpty() { return total() == 0; }

    public boolean accepts(Item item) {
        return filter == null || filter == item;
    }

    public int add(Item item, int amount) {
        if (!accepts(item)) return 0;
        items.add(item, amount);
        return amount;
    }
    public Seq<ItemStack> stacks() {
        Seq<ItemStack> out = new Seq<>();
        for (Item item : Vars.content.items()) {
            int amt = items.get(item);
            if (amt > 0) out.add(new ItemStack(item, amt));
        }
        return out;
    }
    private Seq<Point2> routePts() {
        Seq<Point2> pts = new Seq<>();
        if (route != null && route.size > 0) {
            for (CableCarTrack.CableCarBuild n : route) {
                if (n != null && n.tile != null) pts.add(new Point2(n.tile.x, n.tile.y));
            }
        } else {
            pts.addAll(pendingRouteTiles);
        }
        return pts;
    }
    private Seq<Point2> returnPts() {
        Seq<Point2> pts = new Seq<>();
        if (returnRoute != null && returnRoute.size > 0) {
            for (CableCarTrack.CableCarBuild n : returnRoute) {
                if (n != null && n.tile != null) pts.add(new Point2(n.tile.x, n.tile.y));
            }
        } else {
            pts.addAll(pendingReturnTiles);
        }
        return pts;
    }

    public void write(Writes write) {
        int count = 0;
        for (Item item : Vars.content.items()) if (items.get(item) > 0) count++;
        write.i(count);
        for (Item item : Vars.content.items()) {
            int amt = items.get(item);
            if (amt <= 0) continue;
            write.str(item.name);
            write.i(amt);
        }
        write.str(filter == null ? "" : filter.name);
        write.i(destinationId);
        write.i(sourceId);
        Seq<Point2> routePts = routePts();
        write.i(routePts.size);
        for (Point2 p : routePts) { write.i(p.x); write.i(p.y); }
        write.i(routeIndex);
        Seq<Point2> retPts = returnPts();
        write.i(retPts.size);
        for (Point2 p : retPts) { write.i(p.x); write.i(p.y); }
        write.i(returnIndex);
        write.f(progress);
        write.b((byte)(returning ? 1 : 0));
    }

    public void read(Reads read) {
        int n = read.i();
        items.clear();
        for (int i = 0; i < n; i++) {
            String name = read.str();
            int amt = read.i();
            Item item = Vars.content.item(name);
            if (item != null) items.add(item, amt);
        }
        String fname = read.str();
        this.filter = fname.isEmpty() ? null : Vars.content.item(fname);
        destinationId = read.i();
        sourceId = read.i();

        int rn = read.i();
        pendingRouteTiles.clear();
        for (int i = 0; i < rn; i++) {
            pendingRouteTiles.add(new Point2(read.i(), read.i()));
        }
        routeIndex = read.i();

        int rrn = read.i();
        pendingReturnTiles.clear();
        for (int i = 0; i < rrn; i++) {
            pendingReturnTiles.add(new Point2(read.i(), read.i()));
        }
        returnIndex = read.i();

        progress = read.f();
        returning = read.b() != 0;
        route.clear();
        returnRoute.clear();
        currentNode = null;
        nextNode = null;
        path = null;
    }
    public boolean resolveRoutes() {
        route.clear();
        for (Point2 p : pendingRouteTiles) {
            Tile tile = Vars.world.tile(p.x, p.y);
            if (tile != null && tile.build instanceof CableCarTrack.CableCarBuild node) route.add(node);
        }
        returnRoute.clear();
        for (Point2 p : pendingReturnTiles) {
            Tile tile = Vars.world.tile(p.x, p.y);
            if (tile != null && tile.build instanceof CableCarTrack.CableCarBuild node) returnRoute.add(node);
        }

        boolean ok = route.size == pendingRouteTiles.size
                && (!returning || returnRoute.size == pendingReturnTiles.size);

        rebuildRuntimeState();
        return ok;
    }
    public void rebuildRuntimeState() {
        path = null;
        Seq<CableCarTrack.CableCarBuild> active = returning ? returnRoute : route;
        int idx = returning ? returnIndex : routeIndex;
        if (active == null || active.size == 0) {
            currentNode = null;
            nextNode = null;
            return;
        }
        if (idx < 0) idx = 0;
        if (idx >= active.size) idx = active.size - 1;
        currentNode = active.get(idx);
        nextNode = idx < active.size - 1 ? active.get(idx + 1) : null;
        if (currentNode instanceof CableCarTrack.CableCarBuild cur
                && nextNode instanceof CableCarTrack.CableCarBuild nxt
                && progress > 0f && progress < 1f) {
            CableCarTrack c1 = (CableCarTrack) cur.block;
            CableCarTrack c2 = (CableCarTrack) nxt.block;
            path = c1.pathOf(cur.x, cur.y, nxt.x, nxt.y, c1.wheelSize, c2.wheelSize);
        }
    }
}