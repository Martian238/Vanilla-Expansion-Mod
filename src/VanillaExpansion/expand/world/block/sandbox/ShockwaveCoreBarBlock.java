package VanillaExpansion.expand.world.block.sandbox;

import VanillaExpansion.expand.world.block.crux.ShockwaveCoreBlock;
import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.*;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Align;
import arc.util.Log;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.content.UnitTypes;
import mindustry.game.Team;
import mindustry.game.Teams;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Groups;
import mindustry.graphics.Layer;
import mindustry.type.Category;
import mindustry.type.Item;
import mindustry.ui.Fonts;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.blocks.storage.CoreBlock;
import mindustry.world.meta.BuildVisibility;

import static mindustry.Vars.headless;
import static mindustry.Vars.state;

public class ShockwaveCoreBarBlock extends Block {
    public ShockwaveCoreBarBlock(String name) {
        super(name);
        clipSize = 80000f;
        forceDark = true;
        placeableLiquid = true;
        buildVisibility = BuildVisibility.sandboxOnly;
        privileged = true;
        category = Category.logic;
        update = true;
        solid = true;
        targetable = false;
        canOverdrive = false;
        size = 1;
        underBullets = true;
        rebuildable = false;
        createRubble = false;
        drawCracks = false;
        destructible = false;
        noUpdateDisabled = false;
    }

    public float scale = 1778f / 3072f;
    public Color white = Color.white;
    public Color black = Color.black;
    public boolean smoothAppear = true;
    public float detectInterval = 120f;

    public TextureRegion iconRegion = new TextureRegion();

    @Override
    public void load(){
        super.load();
        if(headless) return;
        iconRegion = Core.atlas.find("ve-bar-shockwave-core");
    }

    @Override
    public boolean checkForceDark(Tile tile){
        return !accessible();
    }
    public boolean accessible(){
        return !privileged || state.rules.editor || state.playtestingMap != null || state.rules.allowEditWorldProcessors;
    }

    public class ShockwaveCoreBarBlockBuild extends Building {
        @Override
        public boolean collide(Bullet other){
            return !privileged || destructible;
        }
        @Override
        public void damage(float damage){
            if(!privileged || destructible){
                super.damage(damage);
            }
        }
        @Override
        public boolean canPickup(){
            return false;
        }

        public Seq<ShockwaveCoreBlock.ShockwaveCoreBuild> cores = new Seq<>();
        private float detectTimer = 0;
        public int currentCore = 0;
        public ShockwaveCoreBlock.ShockwaveCoreBuild lastActiveCore;

        public void scan(){
            cores.clear();
            //直接由敌方队伍查找核心
            for(CoreBlock.CoreBuild c : state.teams.cores(state.rules.waveTeam)){
                if(c != null && !c.dead && c instanceof ShockwaveCoreBlock.ShockwaveCoreBuild sc && !cores.contains(sc)){
                    cores.add(sc);
                }
            }
        }

        @Override
        public void updateTile(){
            if(detectTimer <= 0){
                detectTimer = detectInterval;
                scan();
            }
            detectTimer -= Time.delta;

            //检查核是否正常
            for(int i = 0; i < cores.size; i++){
                if(cores.get(i) == null || cores.get(i).dead) {
                    scan();
                    break;
                }
            }

            //有多个核时，启用则自动依次开启
            //只有一个核时，启用则自动开启该核
            if(enabled) {
                if (cores.size > 1) {
                    if (currentCore >= cores.size) currentCore = 0;
                    ShockwaveCoreBlock.ShockwaveCoreBuild current = cores.get(currentCore);
                    for (int i = 0; i < cores.size; i++) {
                        ShockwaveCoreBlock.ShockwaveCoreBuild core = cores.get(i);
                        if (i == currentCore && !core.enabled) {
                            core.turnOn();
                            continue;
                        }
                        if (i != currentCore && core.enabled) core.turnOff();
                    }
                    if (current.getReleased()) {
                        currentCore++;
                        if (currentCore >= cores.size) currentCore = 0;
                        current.turnOff();
                        cores.get(currentCore).turnOn();
                    }
                    if (current.getProgress() > 0) lastActiveCore = current;
                } else {
                    currentCore = 0;
                    if (cores.size > 0) {
                        lastActiveCore = cores.get(0);
                        if (!lastActiveCore.enabled) lastActiveCore.turnOn();
                    }
                }
            }
            prog = lastActiveCore == null ? 0 : lastActiveCore.getProgress();

            barUpdate();
        }

        @Override
        public byte version(){
            return 3;
        }
        @Override
        public void write(Writes write){
            super.write(write);
            write.bool(enabled);
            write.i(currentCore);
        }
        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            if(revision >= 3){
                enabled = read.bool();
                currentCore = read.i();
            }
        }

        public boolean hasActiveCore(){
            return cores.contains(sc -> sc.enabled);
        }

        public static float barScale = 1;
        public float lengthMultiplier = 0f;
        public String text = "";
        public boolean drawBar = false;
        public float prog = 0;
        public boolean subShine = false;
        public float subShineTimer = 0f;
        public boolean subColorChange;

        public void barUpdate(){
            drawBar = hasActiveCore();
            if(!drawBar) {
                lengthMultiplier = 0f;
                return;
            }
            barScale = Core.settings.getFloat("ve-endfield-health-bar-scale", 1);
            if(lengthMultiplier < 1 && Vars.ui.hudfrag.shown){
                lengthMultiplier = Mathf.lerpDelta(lengthMultiplier, 1f, 0.1f);
                if(lengthMultiplier >= 0.999f) lengthMultiplier = 1f;
            }
            if(Core.settings.getBool("coreitems") && Vars.player.team().core() != null) {
                coreItemRows = 0;
                for (Item item : Vars.content.items()) {
                    if (Vars.player.team().core().items.get(item) > 0) {
                        coreItemRows++;
                    }
                }
                coreItemRows = Mathf.ceil(coreItemRows / 4f);
            }
            text = cores.size > 1 ? Core.bundle.format("bar.shockwavecores", cores.size) : Core.bundle.get("bar.shockwavecore");

            subColorChange = prog < 0;
            if(!subShine && subColorChange) {
                subShineTimer = 40f;
            }
            if(subShineTimer > 0){
                subShineTimer -= Time.delta;
            }
            subShine = subColorChange;
        }

        @Override
        public void draw(){
            super.draw();
            if(headless) return;
            drawBar();
        }

        private int coreItemRows = 0;
        public Color subColor = Color.valueOf("f25555");
        public Color subColorTo = subColor.cpy().lerp(Color.white, 0.5f);
        public Color subChangeColor = Color.valueOf("ffffff");

        public void drawBar(){
            if(!drawBar) return;

            float camW = Core.camera.width * barScale;
            float camH = Core.camera.height;
            float camX = Core.camera.position.x;
            float camY = Core.camera.position.y;
            float x = camX;
            float w = camW * 0.5f * (smoothAppear ? lengthMultiplier : 1f);
            float uiScale = Core.settings.getInt("uiscale", 100) / 100f;
            float y = camY + camH * (0.425f - (state.isPaused() ? 0.04f * uiScale : 0f) - Mathf.clamp(barScale - 1f) * 0.025f);
            if(Core.settings.getBool("coreitems")){
                y -= camH * 0.0275f * coreItemRows * uiScale;
            }
            float h = camW * scale * 0.0246f; //camH * 0.0246f;
            float thick = camW * 0.0025f;

            //shadow
            Draw.z(Layer.end - 10f);
            Draw.color(black);
            Draw.alpha(0.25f);
            Draw.rect(UnitTypes.dagger.softShadowRegion, x, y, w * 2.5f, h * 6f);

            //frame
            Draw.color(white);
            Draw.alpha(1f);
            Lines.stroke(thick * 0.5f);
            float x1 = x - w * 0.5f - thick * 2f;
            float x2 = x + w * 0.5f + thick * 2f;
            Lines.line(x1, y, x1 + thick, y);
            Lines.line(x2, y, x2 - thick, y);

            //bar
            float b2dy = 0;
            float b2fh = h * 0.45f;
            float b2h = h * 0.45f - thick * 1f;
            float b2w = w - thick * 1f;
            Draw.color(black);
            Draw.alpha(0.5f);
            Fill.rect(x, y - b2dy, w, b2fh);
            Draw.alpha(1f);
            float currentSubFullness = Mathf.clamp(prog);
            if(subColorChange) {
                Draw.color(subChangeColor);
                Fill.rect(x - 0.5f * b2w * (1 - currentSubFullness), y - b2dy, w * currentSubFullness, b2h);
            }else{
                Draw.color(white);
                float endColorBits = subColor.cpy().lerp(subColorTo, 1 - currentSubFullness).toFloatBits();
                Fill.quad(x - 0.5f * b2w, y - b2dy - 0.5f * b2h, endColorBits,
                        x - 0.5f * b2w, y - b2dy + 0.5f * b2h, endColorBits,
                        x + b2w * (currentSubFullness - 0.5f), y - b2dy + 0.5f * b2h, subColorTo.toFloatBits(),
                        x + b2w * (currentSubFullness - 0.5f), y - b2dy - 0.5f * b2h, subColorTo.toFloatBits());
            }
            if(subShineTimer > 0){
                Draw.color(white);
                Draw.alpha(subShineTimer / 40f);
                Fill.rect(x, y - b2dy, b2w, b2h);
                Draw.alpha(1f);
                float colorBits1 = white.cpy().a(subShineTimer / 40f).toFloatBits();
                float colorBits2 = white.cpy().a(0f).toFloatBits();
                Fill.quad(x - b2w * 0.8f, y - b2dy - 0.5f * b2h, colorBits2,
                        x - b2w * 0.8f, y - b2dy + 0.5f * b2h, colorBits2,
                        x - b2w * 0.5f, y - b2dy + 0.5f * b2h, colorBits1,
                        x - b2w * 0.5f, y - b2dy - 0.5f * b2h, colorBits1);
                Fill.quad(x + b2w * 0.5f, y - b2dy - 0.5f * b2h, colorBits1,
                        x + b2w * 0.5f, y - b2dy + 0.5f * b2h, colorBits1,
                        x + b2w * 0.8f, y - b2dy + 0.5f * b2h, colorBits2,
                        x + b2w * 0.8f, y - b2dy - 0.5f * b2h, colorBits2);
            }

            //name
            float nameLen = 0;
            Font font = Fonts.def;
            GlyphLayout l = Pools.obtain(GlyphLayout.class, GlyphLayout::new);
            boolean ints = font.usesIntegerPositions();
            font.getData().setScale(camW * 0.02f / font.getData().lineHeight);
            font.setUseIntegerPositions(false);

            l.setText(font, text, Color.white, 1000000f, Align.left, false);
            float offset = h * 1.75f;
            Draw.color();
            Draw.alpha(1f);
            font.setColor(white);
            font.draw(text, x - l.width / 2f, y + offset, 1000000f, Align.left, false);
            font.setUseIntegerPositions(ints);
            font.getData().setScale(1f);
            nameLen = l.width;

            Pools.free(l);
            Draw.color();
            Draw.alpha(1f);

            //icon
            Draw.color(black);
            Draw.alpha(0.25f);
            float iconSize = h * 1.75f;
            float pix = iconSize / 64f;
            float iconX = x - (nameLen > 0 ? nameLen * 0.5f + 0.6f * iconSize : 0f);
            Draw.rect(iconRegion, iconX,
                        y + h * 1.75f - pix * 6f - iconSize * 0.3f, iconSize, iconSize);
            Draw.rect(iconRegion, iconX,
                        y + h * 1.75f - pix * 4f - iconSize * 0.3f, iconSize, iconSize);
            Draw.color();
            Draw.alpha(1f);
            Draw.rect(iconRegion, iconX,
                        y + h * 1.75f - iconSize * 0.3f, iconSize, iconSize);
        }
    }
}
