package VanillaExpansion.expand.world.block.distribution;

import arc.math.Mathf;
import arc.struct.ObjectMap;
import arc.struct.ObjectSet;
import arc.struct.Seq;
import mindustry.Vars;
import mindustry.gen.Building;

public class CableRouter {

    private static final ObjectSet<Building> visited = new ObjectSet<>();
    private static final Seq<Building> queue = new Seq<>();
    public static Seq<CableCarTrack.CableCarBuild> findPath(CableCarTrack.CableCarBuild start, CableParcel parcel) {
        if (start == null) return null;

        visited.clear();
        queue.clear();
        visited.add(start);
        queue.add(start);

        ObjectMap<CableCarTrack.CableCarBuild, CableCarTrack.CableCarBuild> parent = new ObjectMap<>();
        parent.put(start, null);

        Seq<ParcelUnpacker.ParcelUnpackerBuild> candidates = new Seq<>();

        for (int head = 0; head < queue.size; head++) {
            CableCarTrack.CableCarBuild cur = (CableCarTrack.CableCarBuild) queue.get(head);
            if (cur instanceof ParcelUnpacker.ParcelUnpackerBuild unpacker
                    && !unpacker.isFull()
                    && unpacker.acceptsParcel(parcel)) {
                candidates.add(unpacker);
            }
            for (CableCarTrack.Link l : cur.links) {
                Building nbB = Vars.world.build(l.dx + cur.tile.x, l.dy + cur.tile.y);
                if (nbB instanceof CableCarTrack.CableCarBuild nb && !visited.contains(nb)) {
                    visited.add(nb);
                    queue.add(nb);
                    parent.put(nb, cur);
                }
            }
        }

        if (candidates.isEmpty()) return null;
        ParcelUnpacker.ParcelUnpackerBuild best = null;
        for (ParcelUnpacker.ParcelUnpackerBuild c : candidates) {
            if (best == null) {
                best = c;
                continue;
            }
            if (c.priority != best.priority) {
                if (c.priority > best.priority) best = c;
            } else {
                float cSpace = c.block.itemCapacity - c.items.total();
                float bSpace = best.block.itemCapacity - best.items.total();
                if (Math.abs(cSpace - bSpace) > 0.001f) {
                    if (cSpace > bSpace) best = c;
                } else {
                    float cd = Mathf.dst2(c.x, c.y, start.x, start.y);
                    float bd = Mathf.dst2(best.x, best.y, start.x, start.y);
                    if (cd < bd) best = c;
                }
            }
        }
        Seq<CableCarTrack.CableCarBuild> path = new Seq<>();
        for (CableCarTrack.CableCarBuild n = best; n != null; n = parent.get(n)) {
            path.add(n);
        }
        path.reverse();
        return path;
    }

    public static Seq<CableCarTrack.CableCarBuild> findReturnPath(
            CableCarTrack.CableCarBuild start, CableCarTrack.CableCarBuild target) {
        if (start == null || target == null) return null;
        if (start == target) {
            Seq<CableCarTrack.CableCarBuild> single = new Seq<>();
            single.add(start);
            return single;
        }

        visited.clear();
        queue.clear();
        visited.add(start);
        queue.add(start);

        ObjectMap<CableCarTrack.CableCarBuild, CableCarTrack.CableCarBuild> parent = new ObjectMap<>();
        parent.put(start, null);

        boolean found = false;
        for (int head = 0; head < queue.size; head++) {
            CableCarTrack.CableCarBuild cur = (CableCarTrack.CableCarBuild) queue.get(head);
            if (cur == target) {
                found = true;
                break;
            }
            for (CableCarTrack.Link l : cur.links) {
                Building nbB = Vars.world.build(l.dx + cur.tile.x, l.dy + cur.tile.y);
                if (nbB instanceof CableCarTrack.CableCarBuild nb && !visited.contains(nb)) {
                    visited.add(nb);
                    queue.add(nb);
                    parent.put(nb, cur);
                }
            }
        }

        if (!found) return null;

        Seq<CableCarTrack.CableCarBuild> path = new Seq<>();
        for (CableCarTrack.CableCarBuild n = target; n != null; n = parent.get(n)) {
            path.add(n);
        }
        path.reverse();
        return path;
    }
}
