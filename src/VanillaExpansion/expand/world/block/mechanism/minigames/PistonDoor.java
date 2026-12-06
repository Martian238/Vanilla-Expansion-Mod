package VanillaExpansion.expand.world.block.mechanism.minigames;

import arc.Core;
import arc.audio.Sound;
import arc.func.Boolf;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.entities.Effect;
import mindustry.entities.Units;
import mindustry.gen.*;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.meta.BuildVisibility;

import static mindustry.Vars.*;

public class PistonDoor extends MinigameBlock {
    public PistonDoor(String name) {
        super(name);
        size = 1;
        hasShadow = false;
        autoResetEnabled = false;
        rotate = true;
        rotateDraw = true;
        rotateDrawEditor = true;
    }

    public Sound openSound = Sounds.none;
    public Sound closeSound = Sounds.none;
    public float soundVolume = 0.5f;
    public float moveTime = 8f;
    public int length = 2;
    public float closeShake = 1f;
    /** 收缩贴图而不是平移 */
    public boolean shrink = false;
    /** 用本体贴图作为门的贴图，而不是单独的 */
    public boolean useDefaultRegion = false;

    /** 同队阻碍单位会阻止门关上 */
    public boolean sameTeamBlock = true;
    /** 任何阻碍单位都会阻止门关上 */
    public boolean anyBlock = false;

    public TextureRegion doorRegion = new TextureRegion();
    public TextureRegion bottomRegion = new TextureRegion();

    //关闭后产生的子方块，来自RectangleBlock类
    public static class PistonDoorPart extends Block {
        public PistonDoorPart(String name){
            super(name);
            update = true;
            solid = true;
            configurable = false;
            buildVisibility = BuildVisibility.hidden;
            ambientSound = Sounds.none;
            placeablePlayer = false;
            health = -1;
            targetable = false;
            buildType = PistonDoorPartBuild::new;
            destructible = false;
            breakable = false;
            createRubble = false;
            hasShadow = false;
        }
        @Override
        public void load(){
            if (Vars.headless) return;
            super.load();
            region = Core.atlas.find("ve-alev-weapon");
        }
        public static class PistonDoorPartBuild extends Building {
            public Building owner;
            @Override
            public void update(){
                super.update();
                if(owner == null || (owner instanceof PistonDoorBuild p && !p.actualEnabled)){
                    tile.setAir();
                }else if(!owner.isAdded()){
                    tile.setAir();
                }else if(world.tile(owner.pos()) != owner.tile){
                    tile.setAir();
                }
            }
            public void setOwner(Building owner){
                this.owner = owner;
            }
            @Override
            public void draw(){}
            @Override
            public boolean collide(Bullet other){
                return false;
            }
            @Override
            public boolean canPickup(){
                return false;
            }
            @Override
            public void write(Writes write) {
                super.write(write);
                write.i(owner == null ? -1 : owner.pos());
            }
            @Override
            public void read(Reads read, byte revision) {
                super.read(read, revision);
                int pos = read.i();
                if (pos != -1) {
                    owner = world.build(pos);
                }
            }
            @Override
            public boolean onSolid() {
                Tile tile = tileOn();
                return tile == null || (tile.solid() && (owner == null || owner instanceof PistonDoorBuild p && p.actualEnabled));
            }
        }
        @Override
        public boolean canBreak(Tile tile){
            return false;
        }
    }

    public static PistonDoorPart doorPart;

    public void registerRectangleTile(){
        doorPart = new PistonDoorPart(name + "-part");
        if (!Vars.headless) {
            doorPart.load();
        }
    }

    @Override
    public void load(){
        super.load();
        if(headless) return;
        doorRegion = Core.atlas.find(name + "-door");
        bottomRegion = Core.atlas.find(name + "-bottom");
    }

    @Override
    public void init(){
        super.init();
        if(size > 1){
            if(length == 2) length = size;
            size = 1;
        }
        clipSize = 2 * length * tilesize;
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        float of = length * tilesize / 2f - tilesize / 2f;
        float len = length * tilesize;
        float dx = x * tilesize + offset + of * rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0;
        float dy = x * tilesize + offset + of * rotation % 2 == 1 ? (rotation == 1 ? 1 : -1) : 0;
        boolean hor = rotation % 2 == 0;
        Drawf.dashRect(player.team().color, dx, dy, hor ? len : tilesize, hor ? tilesize : len);
    }

    public class PistonDoorBuild extends MinigameBlockBuild {
        public float status = 0; //0关1开
        public boolean wasEnabled = true;
        public Seq<Building> doorParts = new Seq<>();
        public boolean actualEnabled = true;
        @Override
        public boolean onSolid() {
            Tile tile = tileOn();
            return tile == null || tile.solid() || actualEnabled;
        }
        public boolean checkSolid() {
            return actualEnabled;
        }
        public Boolf<Unit> canBeObstacle = u ->
                (anyBlock || (sameTeamBlock && u.team == team))
                && !u.isFlying()
                && !((u instanceof LegsUnit && u.type.allowLegStep) || u instanceof CrawlUnit);
        public boolean hasObstacle(){
            if(!anyBlock && !sameTeamBlock) return false;
            float extra = tilesize * 0.55f;
            for(int i = 0; i < length; i++){
                float tx = x + i * (rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0) * tilesize;
                float ty = y + i * (rotation % 2 == 1 ? (rotation == 1 ? 1 : -1) : 0) * tilesize;
                float r = extra + tilesize / 2f;
                if(Units.anyEntities(tx - r, ty - r, 2 * r, 2 * r, canBeObstacle)) return true;
            }
            return false;
        }
        @Override
        public void updateTile(){
            if(enabled != actualEnabled){
                if(!enabled || !hasObstacle()){
                    actualEnabled = enabled;
                }
            }
            if(doorParts.isEmpty() && actualEnabled){
                createParts();
            }
            if(actualEnabled && status > 0){
                status -= Time.delta / moveTime;
            }else if(!actualEnabled && status < 1){
                status += Time.delta / moveTime;
            }else{
                status = Mathf.clamp(status);
            }
            if(wasEnabled != actualEnabled){
                if(actualEnabled){
                    createParts();
                    if(!headless){
                        closeSound.at(x, y, 1, soundVolume);
                        Time.run(moveTime, () -> {
                            Effect.shake(closeShake, closeShake * 2f, x, y);
                        });
                    }
                }else{
                    clearParts();
                    if(!headless)openSound.at(x, y, 1, soundVolume);
                }
                wasEnabled = actualEnabled;
            }
        }
        @Override
        public void onRemoved(){
            clearParts();
            super.onRemoved();
        }
        public void clearParts(){
            for(Building p : doorParts){
                p.tile.setAir();
            }
        }
        public void createParts(){
            for(int i = 1; i < length; i++){
                int tx = tileX() + i * (rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0);
                int ty = tileY() + i * (rotation % 2 != 0 ? (rotation == 1 ? 1 : -1) : 0);
                Tile partTile = world.tile(tx, ty);
                if (partTile == null)
                    continue;
                partTile.setBlock(doorPart, team, rotation);
                if(partTile.build instanceof PistonDoorPart.PistonDoorPartBuild p){
                    p.setOwner(this);
                    doorParts.add(p);
                }else{
                    if(partTile.build != null){
                        partTile.setAir();
                        partTile.setBlock(doorPart, team, rotation);
                        if(partTile.build instanceof PistonDoorPart.PistonDoorPartBuild p) {
                            p.setOwner(this);
                            doorParts.add(p);
                        }else{
                            Log.info("door err");
                        }
                    }
                }
            }
        }
        @Override
        public void draw(){
            //贴图是横着的长方形，宽为门的长度，高1格，上亮下暗
            float prog = 0.5f + 0.5f * Mathf.cosDeg(status * 180f);
            float len = length * prog * tilesize;
            float lenFull = length * tilesize;
            float offset = -0.5f * tilesize + len/2;
            float offsetFull = -0.5f * tilesize + lenFull/2;
            float offsetMove = (prog - 0.5f) * length * tilesize - tilesize / 2f;
            TextureRegion dr = useDefaultRegion ? region : doorRegion;
            if(rotation == 0){
                Draw.z(Layer.floor + 0.1f);
                Draw.rect(bottomRegion, x + offsetFull, y, lenFull, tilesize);
                Draw.z(Layer.block - 0.02f);
                if(shrink)
                    Draw.rect(dr, x + offset, y, len, tilesize);
                else
                    Draw.rect(dr, x + offsetMove, y, lenFull, tilesize);
            }else if(rotation == 2){
                Draw.z(Layer.floor + 0.1f);
                Draw.rect(bottomRegion, x - offsetFull, y, lenFull, tilesize);
                Draw.z(Layer.block - 0.02f);
                if(shrink)
                    Draw.rect(dr, x - offset, y, len, tilesize);
                else
                    Draw.rect(dr, x - offsetMove, y, lenFull, tilesize);
            }else if(rotation == 1){
                Draw.z(Layer.floor + 0.1f);
                Draw.rect(bottomRegion, x, y + offsetFull, lenFull, tilesize, -90f);
                Draw.z(Layer.block - 0.02f);
                if(shrink)
                    Draw.rect(dr, x, y + offset, len, tilesize, -90f);
                else
                    Draw.rect(dr, x, y + offsetMove, lenFull, tilesize, -90f);
            }else{
                Draw.z(Layer.floor + 0.1f);
                Draw.rect(bottomRegion, x, y - offsetFull, lenFull, tilesize, -90f);
                Draw.z(Layer.block - 0.02f);
                if(shrink)
                    Draw.rect(dr, x, y - offset, len, tilesize, -90f);
                else
                    Draw.rect(dr, x, y - offsetMove, lenFull, tilesize, -90f);
            }
            for(int i = -1; i < length + 1; i++){
                float r = tilesize * 2.25f;
                float tx = x + i * tilesize * (rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0);
                float ty = y + i * tilesize * (rotation % 2 != 0 ? (rotation == 1 ? 1 : -1) : 0);
                if(i > -1) {
                    Draw.z(Layer.floor + 0.11f);
                }else{
                    Draw.z(Layer.block - 0.01f);
                }
                Drawf.squareShadow(tx, ty, r, prog);
            }
        }
        @Override
        public byte version(){
            return 2;
        }
        @Override
        public void write(Writes write) {
            super.write(write);
            write.bool(enabled);
            write.bool(wasEnabled);
            write.f(status);
            write.bool(actualEnabled);
        }
        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            enabled = read.bool();
            wasEnabled = read.bool();
            status = read.f();
            if(revision >= 2){
                actualEnabled = read.bool();
            }else{
                actualEnabled = enabled;
            }
        }
    }
}
