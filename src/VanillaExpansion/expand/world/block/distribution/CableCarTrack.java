package VanillaExpansion.expand.world.block.distribution;

import arc.*;
import arc.func.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import arc.util.io.*;
import mindustry.*;
import mindustry.entities.TargetPriority;
import mindustry.entities.units.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.meta.*;
import static arc.math.Mathf.pi;
import static mindustry.Vars.*;

public class CableCarTrack extends Block {

    protected final static Seq<CableCarBuild> tempBuilds = new Seq<>();
    public float wheelSize = 4f;
    public float maxRange = 5f;
    public int maxConnections = 4;
    public TextureRegion basket;
    public TextureRegion rotator;
    public TextureRegion parcel;
    //移动1格秒数
    public float secondsPerTile = 6.0f;
    public String basketTextureName = "cable-car-track";

    public CableCarTrack(String name) {
        super(name);
        configurable = true;
        update = true;
        solid = true;
        underBullets = true;
        hasItems = false;
        unloadable = false;
        group = BlockGroup.transportation;
        allowDiagonal = false;
        copyConfig = false;
        ignoreResizeConfig = true;
        diagonalConfigInventory = true;
        priority = TargetPriority.transport;

        config(Integer.class, (CableCarBuild build, Integer point) -> {
            Building other = world.build(point);
            if (other instanceof CableCarBuild ocb) {
                if (build.isConnected(ocb)) build.disconnectTo(ocb);
                else if (linkValid(build, other) && build.validConnections() < build.maxLinks())
                    build.connectTo(ocb);
            }
        });
        config(Point2[].class, (CableCarBuild build, Point2[] value) -> {
            build.disconnectAll();
            for (Point2 p : value) {
                int newPos = Point2.pack(p.x + build.tileX(), p.y + build.tileY());
                configurations.get(Integer.class).get(build, newPos);
            }
        });
    }

    @Override
    public void load() {
        super.load();
        basket  = loadBasketTex();
        rotator = loadTex("rotator");
        parcel  = loadTex("parcel");
    }
    @Override
    public void init() {
        super.init();
        clipSize = Math.max(clipSize, maxRange * tilesize + wheelSize);
        updateClipRadius((maxRange + 0.5f) * tilesize);
    }
    protected TextureRegion loadTex(String suffix) { return Core.atlas.find(name + "-" + suffix); }
    protected TextureRegion loadBasketTex() { return Core.atlas.find(basketTextureName + "-basket"); }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid) {
        super.drawPlace(x, y, rotation, valid);
        Tile tile = Vars.world.tile(x, y);
        if (tile != null) {
            Lines.stroke(1f);
            Draw.color(Pal.placing);
            Drawf.circles(x * 8f + offset, y * 8f + offset, maxRange * 8f);
        }
    }

    @Override
    public void handlePlacementLine(Seq<BuildPlan> plans) {
        for (int i = 0; i < plans.size - 1; i++) {
            var cur = plans.get(i);
            var next = plans.get(i + 1);
            if (Mathf.dst(cur.x - next.x, cur.y - next.y) <= maxRange) {
                cur.config = new Point2(next.x - cur.x, next.y - cur.y);
            }
        }
    }

    public void
    getPotentialLinks(Tile tile, Team team, Cons<Building> others) {
        tempBuilds.clear();
        ObjectSet<Building> used = new ObjectSet<>();
        if (tile.build instanceof CableCarBuild self) {
            for (Link l : self.links) {
                Building b = world.build(l.dx + tile.x, l.dy + tile.y);
                if (b != null) used.add(b);
            }
        }
        Boolf<Building> valid = other -> other != null && other.tile != tile
                && other.team == team
                && other instanceof CableCarBuild cb
                && !used.contains(other)
                && overlaps(tile.x * tilesize + offset, tile.y * tilesize + offset, other.tile, maxRange * tilesize)
                && cb.validConnections() < cb.maxLinks();

        Geometry.circle(tile.x, tile.y, (int)(maxRange + 2), (x, y) -> {
            Building other = world.build(x, y);
            if (valid.get(other) && !tempBuilds.contains((CableCarBuild) other)) {
                tempBuilds.add((CableCarBuild) other);
            }
        });
        tempBuilds.sort((a, b) -> Float.compare(a.dst2(tile), b.dst2(tile)));
        for (CableCarBuild b : tempBuilds) others.get(b);
    }

    protected boolean overlaps(float srcx, float srcy, Tile other, float range) {
        return Intersector.overlaps(Tmp.cr1.set(srcx, srcy, range), other.getHitbox(Tmp.r1));
    }
    protected boolean overlaps(Building src, Building other, float range) { return overlaps(src.x, src.y, other.tile, range); }

    public boolean linkValid(Building tile, Building link) { return linkValid(tile, link, true); }
    public boolean linkValid(Building tile, Building link, boolean checkMaxNodes) {
        if (tile == link || !(link instanceof CableCarBuild cbb) || tile.team != link.team || !(tile instanceof CableCarBuild cbb2)) return false;
        if (overlaps(tile, link, maxRange * tilesize) || (link.block instanceof CableCarTrack node && overlaps(link, tile, node.maxRange * tilesize))) {
            if (checkMaxNodes && link.block instanceof CableCarTrack node) {
                return cbb.validConnections() < cbb.maxLinks() || cbb.isConnected(cbb2);
            }
            return true;
        }
        return false;
    }

    public void drawCable(Team team, float x1, float y1, float x2, float y2, float size1, float size2) {
        final float d = Mathf.dst(x2 - x1, y2 - y1);
        final float f = Mathf.sqrt(d * d - Mathf.sqr(size2 - size1));
        final float a = size1 > size2 ? Mathf.atan2(size1 - size2, f) : (size1 < size2 ? pi - Mathf.atan2(size2 - size1, f) : Mathf.halfPi);
        final float a2 = pi - a;
        final float na = Mathf.atan2(x2 - x1, y2 - y1);
        final float ux = (x2 - x1) / d, uy = (y2 - y1) / d;
        final float t2x = rotateX(ux, uy, a) * size1 + x1;
        final float t2y = rotateY(ux, uy, a) * size1 + y1;
        final float t3x = rotateX(ux, uy, -a) * size1 + x1;
        final float t3y = rotateY(ux, uy, -a) * size1 + y1;
        final float t4x = rotateX(ux, uy, a - pi) * (-size2) + x2;
        final float t4y = rotateY(ux, uy, a - pi) * (-size2) + y2;
        final float t5x = rotateX(ux, uy, pi - a) * (-size2) + x2;
        final float t5y = rotateY(ux, uy, pi - a) * (-size2) + y2;
        Lines.stroke(2.5f, team.color.cpy().lerp(Pal.gray, 0.6f));
        Lines.line(t2x, t2y, t4x, t4y);
        Lines.line(t3x, t3y, t5x, t5y);
        ArcCompat.arc(x1, y1, size1, na - a, na + a - (2 * pi));
        ArcCompat.arc(x2, y2, size2, na - a2 + pi, na + a2 + pi - (2 * pi));
        Lines.stroke(1f, team.color.cpy().lerp(Pal.gray, 0.2f));
        Lines.line(t2x, t2y, t4x, t4y);
        Lines.line(t3x, t3y, t5x, t5y);
        ArcCompat.arc(x1, y1, size1, na - a, na + a - (2 * pi));
        ArcCompat.arc(x2, y2, size2, na - a2 + pi, na + a2 + pi - (2 * pi));
    }

    public CablePath pathOf(float x1, float y1, float x2, float y2, float size1, float size2) {
        final float d = Mathf.dst(x2 - x1, y2 - y1);
        final float f = Mathf.sqrt(d * d - Mathf.sqr(size2 - size1));
        final float a = size1 > size2 ? Mathf.atan2(size1 - size2, f) : (size1 < size2 ? pi - Mathf.atan2(size2 - size1, f) : Mathf.halfPi);
        final float a2 = pi - a;
        final float na = Mathf.atan2(x2 - x1, y2 - y1);
        final float ux = (x2 - x1) / d, uy = (y2 - y1) / d;
        final float t2x = rotateX(ux, uy, a) * size1 + x1;
        final float t2y = rotateY(ux, uy, a) * size1 + y1;
        final float t3x = rotateX(ux, uy, -a) * size1 + x1;
        final float t3y = rotateY(ux, uy, -a) * size1 + y1;
        final float t4x = rotateX(ux, uy, a - pi) * (-size2) + x2;
        final float t4y = rotateY(ux, uy, a - pi) * (-size2) + y2;
        final float t5x = rotateX(ux, uy, pi - a) * (-size2) + x2;
        final float t5y = rotateY(ux, uy, pi - a) * (-size2) + y2;
        final float l1 = Math.abs(2 * a - (2 * pi)) * size1;
        final float l2 = Math.abs(2 * a2 - (2 * pi)) * size2;
        final float total = l1 + l2 + f * 2;
        Cons<Float> getPt = len -> {
            float l = Mathf.mod(len, total);
            if (l < l1) {
                float ang = Mathf.lerp(na - a, na + a - (2 * pi), l / l1);
                Tmp.v6.set(Mathf.cos(ang) * size1 + x1, Mathf.sin(ang) * size1 + y1);
            } else if (l < l1 + f) {
                float t = Mathf.curve(l - l1, 0, f);
                Tmp.v6.set(t2x + (t4x - t2x) * t, t2y + (t4y - t2y) * t);
            } else if (l < l1 + f + l2) {
                float t = Mathf.curve(l - l1 - f, 0, l2);
                float ang = Mathf.lerp(na - a2 + pi, na + a2 + pi - (2 * pi), t);
                Tmp.v6.set(Mathf.cos(ang) * size2 + x2, Mathf.sin(ang) * size2 + y2);
            } else {
                float t = Mathf.curve(l - (l1 + f + l2), 0, f);
                Tmp.v6.set(t5x + (t3x - t5x) * t, t5y + (t3y - t5y) * t);
            }
        };
        return new CablePath(getPt, total);
    }

    private static float rotateX(float ux, float uy, float rad) { return ux * Mathf.cos(rad) - uy * Mathf.sin(rad); }
    private static float rotateY(float ux, float uy, float rad) { return ux * Mathf.sin(rad) + uy * Mathf.cos(rad); }

    public static class CablePath {
        public final Cons<Float> getPt;
        public final float total;
        public CablePath(Cons<Float> getPt, float total) { this.getPt = getPt; this.total = total; }
    }
    public static class ArcCompat {
        public static void arc(float x, float y, float radius, float from, float to) {
            int seg = Math.max(8, (int)(Math.abs(to - from) * radius / 4f));
            Lines.beginLine();
            for (int i = 0; i <= seg; i++) {
                float a = Mathf.lerp(from, to, i / (float) seg);
                Lines.linePoint(x + Mathf.cos(a) * radius, y + Mathf.sin(a) * radius);
            }
            Lines.endLine();
        }
    }

    @Override
    public void setBars() {
        super.setBars();
        addBar("connections", entity -> entity instanceof CableCarBuild ccb
                ? new Bar(() -> Core.bundle.format("bar.powerlines", ccb.validConnections(), ccb.maxLinks()),
                () -> Pal.items, () -> (float) ccb.validConnections() / ccb.maxLinks())
                : null);
    }

    public static class Link {
        public final int dx, dy;
        public int dir;
        public Link(int dx, int dy, int dir) { this.dx = dx; this.dy = dy; this.dir = dir; }
    }

    public class CableCarBuild extends Building {
        public Seq<Link> links = new Seq<>();
        public int maxLinks() { return ((CableCarTrack) block).maxConnections; }
        public int validConnections() {
            int n = 0;
            for (Link l : links) {
                Building b = world.build(l.dx + tile.x, l.dy + tile.y);
                if (b instanceof CableCarBuild) n++;
            }
            return n;
        }
        public boolean isConnected(CableCarBuild other) {
            int dx = other.tile.x - tile.x, dy = other.tile.y - tile.y;
            for (Link l : links) if (l.dx == dx && l.dy == dy) return true;
            return false;
        }
        public void connectTo(CableCarBuild other) {
            if (isConnected(other)) return;
            links.add(new Link(other.tile.x - tile.x, other.tile.y - tile.y, 0));
            if (!other.isConnected(this)) other.links.add(new Link(tile.x - other.tile.x, tile.y - other.tile.y, 0));
        }
        public void disconnectTo(CableCarBuild other) {
            int dx = other.tile.x - tile.x, dy = other.tile.y - tile.y;
            links.remove(l -> l.dx == dx && l.dy == dy);
            other.links.remove(l -> l.dx == -dx && l.dy == -dy);
        }
        public void disconnectAll() {
            for (Link l : links) {
                Building b = world.build(l.dx + tile.x, l.dy + tile.y);
                if (b instanceof CableCarBuild ob) ob.links.remove(x -> x.dx == -l.dx && x.dy == -l.dy);
            }
            links.clear();
        }

        @Override
        public void onRemoved() { disconnectAll(); super.onRemoved(); }
        @Override
        public void onDestroyed() { disconnectAll(); super.onDestroyed(); }

        @Override
        public void updateTile() {super.updateTile();}

        @Override
        public void draw() {
            Draw.rect(region, x, y, 0);
            Draw.z(Layer.blockOver);
            if (rotator != null && rotator.found()) {
                Drawf.shadow(rotator, x - 1, y - 1, 0);
                Drawf.spinSprite(rotator, x, y, 0f);
            }
            Draw.z(Layer.power);
            for (Link l : links) {
                Building b = world.build(l.dx + tile.x, l.dy + tile.y);
                if (b instanceof CableCarBuild db) {
                    if (((CableCarTrack) db.block).maxRange < maxRange || db.id < id) {
                        drawCable(team, x, y, db.x, db.y, wheelSize, ((CableCarTrack) db.block).wheelSize);
                    }
                }
            }
            Draw.z(Layer.power - 1f);
            Draw.reset();
            drawTeamTop();
        }

        @Override
        public void drawSelect() {
            super.drawSelect();
            Lines.stroke(1f);
            Draw.color(Pal.accent);
            Drawf.circles(x, y, maxRange * tilesize);
            for (Link l : links) {
                Building b = world.build(l.dx + tile.x, l.dy + tile.y);
                if (b != null) Drawf.square(b.x, b.y, b.block.size * tilesize / 2f + 1f, Pal.accent);
                else Drawf.square((l.dx + tile.x) * 8, (l.dy + tile.y) * 8, tilesize / 2f + 1f, Pal.accent);
            }
            Draw.reset();
        }

        @Override
        public boolean onConfigureBuildTapped(Building other) {
            if (linkValid(this, other)) { configure(other.pos()); return false; }
            if (this == other) {
                if (validConnections() == 0) {
                    int[] total = {0};
                    getPotentialLinks(tile, team, link -> { if (total[0]++ < maxLinks()) configure(link.pos()); });
                } else {
                    for (Link l : new Seq<>(links)) {
                        Building b = world.build(l.dx + tile.x, l.dy + tile.y);
                        if (b != null) configure(b.pos());
                    }
                }
                deselect();
                return false;
            }
            return true;
        }
        private static boolean parcelsRead = false;

        @Override
        public void write(Writes write) {
            super.write(write);
            write.i(links.size);
            for (Link l : links) { write.i(l.dx); write.i(l.dy); write.b(l.dir); }
            ParcelNetwork.INSTANCE.writeAll(write);
        }

        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            int n = read.i();
            links.clear();
            for (int i = 0; i < n; i++) links.add(new Link(read.i(), read.i(), read.b()));
            if (!parcelsRead) {
                parcelsRead = true;
                ParcelNetwork.INSTANCE.readAll(read);
            } else {
                skipParcels(read);
            }
        }

        private static void skipParcels(Reads read) {
            int count = read.i();
            for (int i = 0; i < count; i++) {
                int itemCount = read.i();
                for (int j = 0; j < itemCount; j++) { read.str(); read.i(); }
                read.str();
                read.i();
                read.i();
                int rn = read.i();
                for (int j = 0; j < rn; j++) { read.i(); read.i(); }
                read.i();
                int rrn = read.i();
                for (int j = 0; j < rrn; j++) { read.i(); read.i(); }
                read.i();
                read.f();
                read.b();
            }
        }

        public static void resetParcelSaveFlags() {
            parcelsRead = false;
        }
    }
}