package VanillaExpansion.expand.world.block.mechanism.minigames;

import arc.Core;
import arc.audio.Sound;
import arc.func.Boolf;
import arc.graphics.Blending;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Lines;
import arc.graphics.g2d.TextureRegion;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import mindustry.Vars;
import mindustry.entities.Units;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;
import mindustry.graphics.Drawf;
import mindustry.graphics.Layer;
import mindustry.logic.LAccess;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.meta.BuildVisibility;

import static mindustry.Vars.*;

public class BeamSensor extends MinigameBlock{
    public BeamSensor(String name){
        super(name);
        targetable = false;
        underBullets = true;
        solid = true;
        autoResetEnabled = false;
        rotate = true;
        rotateDraw = false;
        rotateDrawEditor = false;
    }

    public Color offColor = Color.valueOf("00a2e8");
    public Color offColorBright = offColor.cpy().lerp(Color.white, 0.5f);
    public Color onColor = Color.valueOf("98ffa9");
    public Color onColorBright = onColor.cpy().lerp(Color.white, 0.5f);
    public Sound activateSound = Sounds.none;
    public Sound deactivateSound = Sounds.none;
    public float soundVolume = 0.4f;
    public boolean wide = false;
    public boolean detectGround = true;
    public boolean detectAir = true;
    public float beamLayer = Layer.flyingUnitLow + 5f;
    public float detectRange = 4 * tilesize;

    public TextureRegion colorRegion = new TextureRegion();
    public TextureRegion glowRegion = new TextureRegion();
    public TextureRegion horizontalRegion = new TextureRegion();
    public TextureRegion verticalRegion = new TextureRegion();

    public static class BeamSensorPart extends Block {
        public BeamSensorPart(String name){
            super(name);
            update = true;
            solid = true;
            configurable = false;
            buildVisibility = BuildVisibility.hidden;
            ambientSound = Sounds.none;
            placeablePlayer = false;
            health = -1;
            targetable = false;
            buildType = BeamSensorPartBuild::new;
            destructible = false;
            breakable = false;
            createRubble = false;
            hasShadow = true;
        }
        @Override
        public void load(){
            if (Vars.headless) return;
            super.load();
            region = Core.atlas.find("ve-alev-weapon");
        }
        public static class BeamSensorPartBuild extends Building {
            public Building owner;
            @Override
            public void update(){
                super.update();
                if(owner == null){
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
                return owner.onSolid();
            }
        }
        @Override
        public boolean canBreak(Tile tile){
            return false;
        }
    }

    public static BeamSensorPart sensorPart;

    public void registerRectangleTile(){
        sensorPart = new BeamSensorPart(name + "-part");
        if (!Vars.headless) {
            sensorPart.load();
        }
    }

    @Override
    public void init(){
        super.init();
        if(size > 1){
            size = 1;
            wide = true;
        }
        clipSize = 800 * tilesize;
    }

    @Override
    public void load(){
        super.load();
        if(headless) return;
        colorRegion = Core.atlas.find(name + "-color");
        glowRegion = Core.atlas.find(name + "-glow");
        horizontalRegion = Core.atlas.find(name + "-h");
        verticalRegion = Core.atlas.find(name + "-v");
    }

    public boolean canBlockBeam(Tile tile){
        if(tile == null) return true;
        if(tile.build instanceof BeamSensorBuild || tile.build instanceof BeamSensorPart.BeamSensorPartBuild || tile.build instanceof RangedSwitchBlock.RangedSwitchBuild) return false;
        if(tile.solid()) return true;
        return false;
    }
    public int getLengthNormal(int wx, int wy, int rot){
        int dx = rot % 2 == 0 ? (rot == 0 ? 1 : -1) : 0;
        int dy = rot % 2 == 1 ? (rot == 1 ? 1 : -1) : 0;
        for(int i = 1; i <= 800; i++){
            int tx = wx + dx * i;
            int ty = wy + dy * i;
            if(tx < 0 || tx >= state.map.width || ty < 0 || ty >= state.map.height) return Math.min(i - 1, 800);
            Tile tile = world.tile(tx, ty);
            if(canBlockBeam(tile)) return Math.min(i - 1, 800);
        }
        return 800;
    }
    public int getLengthWide(int wx, int wy, int rot){
        int dx = rot % 2 == 0 ? (rot == 0 ? 1 : -1) : 0;
        int dy = rot % 2 == 1 ? (rot == 1 ? 1 : -1) : 0;
        int ox = -dy;
        int oy = dx;
        int result = 800;
        for(int i = 1; i <= 800; i++){
            int tx1 = wx + dx * i;
            int ty1 = wy + dy * i;
            int tx2 = tx1 + ox;
            int ty2 = ty1 + oy;
            if(tx1 < 0 || tx1 >= state.map.width || ty1 < 0 || ty1 >= state.map.height) {
                result = Math.min(i - 1, result);
                break;
            };
            if(tx2 < 0 || tx2 >= state.map.width || ty2 < 0 || ty2 >= state.map.height) {
                result = Math.min(i - 1, result);
                break;
            };
            Tile tile1 = world.tile(tx1, ty1);
            if(canBlockBeam(tile1)) {
                result = Math.min(i - 1, result);
                break;
            }
            Tile tile2 = world.tile(tx2, ty2);
            if(canBlockBeam(tile2)) {
                result = Math.min(i - 1, result);
                break;
            };
        }
        return result;
    }

    @Override
    public void drawPlace(int x, int y, int rotation, boolean valid){
        super.drawPlace(x, y, rotation, valid);
        float len = tilesize * (wide ? getLengthWide(x, y, rotation) : getLengthNormal(x, y, rotation));
        int dx = rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0;
        int dy = rotation % 2 == 1 ? (rotation == 1 ? 1 : -1) : 0;
        float beamX = x * tilesize + offset + (wide ? 0.5f * tilesize * -dy : 0)
                + 0.5f * tilesize * dx;
        float beamY = y * tilesize + offset + (wide ? 0.5f * tilesize * dx : 0)
                + 0.5f * tilesize * dy;
        Drawf.dashLine(offColor, beamX, beamY, beamX + len * dx, beamY + len * dy);
    }

    public class BeamSensorBuild extends MinigameBlockBuild {
        public boolean active = false;
        public boolean wasActive = false;
        public float length = 0;
        public Seq<Building> sensorParts = new Seq<>();
        public boolean triedCreateParts = false;

        @Override
        public void onRemoved(){
            clearParts();
            super.onRemoved();
        }
        public void clearParts(){
            for(Building p : sensorParts){
                p.tile.setAir();
            }
        }
        public void createParts(){
            triedCreateParts = true;
            int tx = tileX() + (rotation % 2 == 1 ? (rotation == 1 ? -1 : 1) : 0);
            int ty = tileY() + (rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0);
            Tile partTile = world.tile(tx, ty);
            if(partTile != null && partTile.build instanceof BeamSensorPart.BeamSensorPartBuild p){
                p.setOwner(this);
                sensorParts.add(p);
                return;
            }
            if (partTile == null) return;
            partTile.setBlock(sensorPart, team, rotation);
            if(partTile.build instanceof BeamSensorPart.BeamSensorPartBuild p){
                p.setOwner(this);
                sensorParts.add(p);
            }
        }

        public int getLength(){
            if(wide) return getLengthWide(tileX(), tileY(), rotation);
            return getLengthNormal(tileX(), tileY(), rotation);
        }
        public Boolf<Unit> canBeDetected = u ->
                u.isAdded()
                        && ((detectGround && u.isGrounded()) || (detectAir && u.isFlying()))
                        && touchBeam(u);
        public float beamX(){
            return x + (wide ? 0.5f * tilesize * (rotation % 2 == 1 ? (rotation == 1 ? -1 : 1) : 0) : 0)
                    + 0.5f * tilesize * (rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0);
        }
        public float beamY(){
            return y + (wide ? 0.5f * tilesize * (rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0) : 0)
                    + 0.5f * tilesize * (rotation % 2 == 1 ? (rotation == 1 ? 1 : -1) : 0);
        }
        public boolean touchBeam(Unit u){
            if(rotation % 2 == 1){
                if(Math.abs(u.x - beamX()) > u.hitSize / 2) return false;
                if(Math.abs(u.y - (beamY() + (rotation == 1 ? 1 : -1) * length / 2)) > (u.hitSize + length) / 2) return false;
            }else{
                if(Math.abs(u.y - beamY()) > u.hitSize / 2) return false;
                if(Math.abs(u.x - (beamX() + (rotation == 0 ? 1 : -1) * length / 2)) > (u.hitSize + length) / 2) return false;
            }
            return true;
        }

        @Override
        public void updateTile(){
            if(!triedCreateParts && wide){
                createParts();
            }
            if(!enabled) return;
            length = tilesize * getLength();
            if(length <= 0) return;
            int dx = rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0;
            int dy = rotation % 2 == 1 ? (rotation == 1 ? 1 : -1) : 0;
            float ex = beamX() + length * dx;
            float ey = beamY() + length * dy;
            float minX = Math.min(beamX(), ex) - detectRange;
            float minY = Math.min(beamY(), ey) - detectRange;
            float maxX = Math.max(beamX(), ex) + detectRange;
            float maxY = Math.max(beamY(), ey) + detectRange;
            active = Units.any(minX, minY, maxX - minX, maxY - minY, canBeDetected);
            if(wasActive != active){
                if(!headless){
                    if(active){
                        activateSound.at(beamX(), beamY(), 1f, soundVolume);
                    }else{
                        deactivateSound.at(beamX(), beamY(), 1f, soundVolume);
                    }
                }
                wasActive = active;
            }
        }

        @Override
        public void draw(){
            float dx = x, dy = y;
            if(!wide){
                Draw.rect(region, dx, dy);
            }else{
                if(rotation % 2 == 0){
                    dy = y + 0.5f * tilesize * (rotation == 0 ? 1 : -1);
                    Draw.rect(verticalRegion, dx, dy);
                }else{
                    dx = x + 0.5f * tilesize * (rotation == 1 ? -1 : 1);
                    Draw.rect(horizontalRegion, dx, dy);
                }
            }
            Draw.color(active ? onColor : offColor);
            Draw.rect(colorRegion, dx, dy, rotation * 90f);
            if(!enabled) return;
            Draw.blend(Blending.additive);
            Draw.alpha(0.25f);
            Draw.rect(glowRegion, dx, dy, rotation * 90f);
            Lines.stroke(0.75f);
            Draw.z(beamLayer);
            Lines.lineAngle(beamX(), beamY(), rotation * 90f, length);
            Draw.alpha(0.5f);
            dx = rotation % 2 == 0 ? (rotation == 0 ? 1 : -1) : 0;
            dy = rotation % 2 == 1 ? (rotation == 1 ? 1 : -1) : 0;
            Fill.circle(beamX() + length * dx,
                    beamY() + length * dy,
                    1f);
            Lines.stroke(0.75f);
            Drawf.light(beamX(), beamY(), beamX() + length * dx, beamY() + length * dy, 2f, Draw.getColor(), 0.35f);
            float e1 = Core.camera.position.x - Core.camera.width / 2 - tilesize;
            float e2 = Core.camera.position.y - Core.camera.height / 2 - tilesize;
            float e3 = Core.camera.position.x + Core.camera.width / 2 + tilesize;
            float e4 = Core.camera.position.y + Core.camera.height / 2 + tilesize;
            Draw.alpha(0.2f);
            for(int i = 0; i * tilesize < length; i++){
                float sx = beamX() + tilesize * i * dx;
                float sy = beamY() + tilesize * i * dy;
                if(sx < e1) {
                    if(rotation == 0) continue; else break;
                }
                if(sy < e2) {
                    if(rotation == 1) continue; else break;
                }
                if(sx > e3) {
                    if(rotation == 2) continue; else break;
                }
                if(sy > e4) {
                    if(rotation == 3) continue; else break;
                }
                float l1 = 0.5f * Mathf.sin((Time.time + i * 1.25f) / 20) + 0.5f;
                float l2 = 0.5f * Mathf.sin((Time.time + i * 1.75f) / -17) + 0.5f;
                Lines.lineAngle(sx + (0.5f - l1 / 2) * tilesize * dx,
                        sy + (0.5f - l1 / 2) * tilesize * dy,
                        rotation * 90f, l1 * tilesize);
                Lines.lineAngle(sx, sy,
                        rotation * 90f, l2 * tilesize);
            }
            Draw.color();
            Draw.blend();
        }

        @Override
        public double sense(LAccess sense){
            if(sense == LAccess.enabled){
                return active ? 1 : 0;
            }else if(sense == LAccess.efficiency){
                return enabled ? 1 : 0;
            }
            return super.sense(sense);
        }

        @Override
        public byte version(){
            return 1;
        }
        @Override
        public void write(Writes write) {
            super.write(write);
            write.bool(enabled);
            write.bool(active);
            write.bool(wasActive);
        }
        @Override
        public void read(Reads read, byte revision) {
            super.read(read, revision);
            enabled = read.bool();
            active = read.bool();
            wasActive = read.bool();
        }
    }
}
