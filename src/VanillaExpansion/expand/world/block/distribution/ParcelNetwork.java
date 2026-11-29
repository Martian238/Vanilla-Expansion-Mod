package VanillaExpansion.expand.world.block.distribution;

import arc.Events;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.TextureRegion;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Tmp;
import arc.util.io.*;
import mindustry.Vars;
import mindustry.game.EventType;
import mindustry.gen.Building;
import mindustry.graphics.Layer;

public class ParcelNetwork {
    public static final ParcelNetwork INSTANCE = new ParcelNetwork();

    public final Seq<CableParcel> parcels = new Seq<>();

    private static boolean registered;

    public void add(CableParcel p) {
        parcels.add(p);
    }

    public void remove(CableParcel p) {
        parcels.remove(p);
    }

    public void clear() {
        parcels.clear();
    }

    public static void register() {
        if (registered) return;
        registered = true;

        Events.run(EventType.Trigger.update, () -> {
            if (Vars.state != null && Vars.state.isGame()) INSTANCE.update(arc.util.Time.delta);
        });

        if (!Vars.headless) {
            Events.run(EventType.Trigger.drawOver, () -> {
                if (Vars.state != null && Vars.state.isGame()) INSTANCE.draw();
            });
        }

        Events.on(EventType.WorldLoadBeginEvent.class, e -> {
            INSTANCE.clear();
            CableCarTrack.CableCarBuild.resetParcelSaveFlags();
        });

        Events.on(EventType.WorldLoadEvent.class, e -> {
            INSTANCE.resolveAllRoutes();
        });
    }

    public void update(float delta) {
        if (Vars.state == null || Vars.state.isPaused()) return;

        for (int i = parcels.size - 1; i >= 0; i--) {
            CableParcel p = parcels.get(i);
            if (!step(p, delta)) {
                parcels.remove(i);
            }
        }
    }

    private boolean step(CableParcel p, float delta) {
        Seq<CableCarTrack.CableCarBuild> active = p.returning ? p.returnRoute : p.route;
        if (active == null || active.size == 0) {
            return false;
        }

        CableCarTrack.CableCarBuild cur = (CableCarTrack.CableCarBuild) p.currentNode;
        if (cur == null || cur.dead) {
            return false;
        }

        int idx = p.returning ? p.returnIndex : p.routeIndex;

        if (idx >= active.size - 1) {
            if (p.returning) {
                return false;
            }
            return arriveOrWait(p, cur, delta);
        }

        CableCarTrack.CableCarBuild next = (CableCarTrack.CableCarBuild) p.nextNode;
        if (next == null || next.dead) {
            if (next instanceof ParcelUnpacker.ParcelUnpackerBuild) {
                return false;
            }
            return false;
        }
        if (!cur.isConnected(next)) {
            return false;
        }

        if (p.path == null) {
            CableCarTrack c1 = (CableCarTrack) cur.block;
            CableCarTrack c2 = (CableCarTrack) next.block;
            p.path = c1.pathOf(cur.x, cur.y, next.x, next.y, c1.wheelSize, c2.wheelSize);
            if (!(p.progress > 0f && p.progress < 1f)) {
                p.progress = 0f;
            }
        }

        CableCarTrack c1 = (CableCarTrack) cur.block;
        float secondsPerTile = c1.secondsPerTile > 0f ? c1.secondsPerTile : 0.5f;
        float totalTiles = p.path.total / Vars.tilesize;
        if (totalTiles <= 0f) totalTiles = 1f;
        p.progress += delta / (secondsPerTile * totalTiles);

        if (p.progress >= 1f) {
            p.currentNode = next;
            p.path = null;
            p.progress = 0f;
            if (p.returning) p.returnIndex++;
            else p.routeIndex++;

            int newIdx = p.returning ? p.returnIndex : p.routeIndex;
            if (newIdx >= active.size - 1) {
                if (p.returning) {
                    return false;
                }
                return arriveOrWait(p, (CableCarTrack.CableCarBuild) p.currentNode, delta);
            }
            p.nextNode = active.get(newIdx + 1);
        }
        return true;
    }
    private boolean arriveOrWait(CableParcel p, CableCarTrack.CableCarBuild node, float delta) {
        if (p.returning) return false;

        if (node instanceof ParcelUnpacker.ParcelUnpackerBuild unpacker) {
            if (unpacker.isFull()) {
                p.waitTimer -= delta / 1000f;
                if (p.waitTimer > 0f) return true;
                p.waitTimer = 1f;
                Seq<CableCarTrack.CableCarBuild> newRoute = CableRouter.findPath(node, p);
                if (newRoute != null && newRoute.size > 1) {
                    p.route = newRoute;
                    p.routeIndex = 0;
                    p.currentNode = newRoute.get(0);
                    p.nextNode = newRoute.get(1);
                    p.path = null;
                    p.progress = 0f;
                    return true;
                }
                return true;
            }

            unpacker.acceptParcel(p);

            CableCarTrack.CableCarBuild dest = (CableCarTrack.CableCarBuild) p.currentNode;
            CableCarTrack.CableCarBuild source = null;
            if (p.sourceId >= 0) {
                Building b = Vars.world.build(p.sourceId);
                if (b instanceof CableCarTrack.CableCarBuild cb) source = cb;
            }
            if (source == null) {
                return false;
            }

            Seq<CableCarTrack.CableCarBuild> backRoute = CableRouter.findReturnPath(dest, source);
            if (backRoute == null || backRoute.size == 0) {
                return false;
            }
            p.returnRoute = backRoute;
            p.returnIndex = 0;
            p.routeIndex = 0;
            p.currentNode = backRoute.get(0);
            p.nextNode = backRoute.size > 1 ? backRoute.get(1) : null;
            p.path = null;
            p.progress = 0f;
            p.returning = true;
            return true;
        }
        return false;
    }

    public void draw() {
        for (CableParcel p : parcels) {
            if (!(p.currentNode instanceof CableCarTrack.CableCarBuild cur)) continue;
            if (p.path == null) continue;

            p.path.getPt.get(p.progress * p.path.total);
            float px = Tmp.v6.x;
            float py = Tmp.v6.y;

            CableCarTrack track = (CableCarTrack) cur.block;
            if (track.basket != null && track.basket.found()) {
                Draw.z(Layer.power - 0.6f);
                Draw.rect(track.basket, px, py, 0);
            }
            //包裹
            Draw.z(Layer.power - 1f);
            TextureRegion tex = track.parcel;
            if (tex != null && tex.found()) {
                Draw.rect(tex, px, py - 0.5f, 0);//偏移
            } else {
                Draw.color(cur.team.color);
                Fill.square(px, py - 0.5f, 3f, 0f);
                Draw.color();
            }
        }
        Draw.reset();
    }
    public void writeAll(Writes write) {
        write.i(parcels.size);
        for (CableParcel p : parcels) {
            p.write(write);
        }
    }

    public void readAll(Reads read) {
        int n = read.i();
        parcels.clear();
        for (int i = 0; i < n; i++) {
            CableParcel p = new CableParcel();
            p.read(read);
            parcels.add(p);
        }
    }

    public void resolveAllRoutes() {
        for (int i = parcels.size - 1; i >= 0; i--) {
            CableParcel p = parcels.get(i);
            boolean ok = p.resolveRoutes();
            if (!ok) {
                parcels.remove(i);
            }
        }
    }
}