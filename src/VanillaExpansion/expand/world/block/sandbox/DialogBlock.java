package VanillaExpansion.expand.world.block.sandbox;

import VanillaExpansion.InitDialogSupport;
import arc.Core;
import arc.Graphics;
import arc.Input;
import arc.audio.Sound;
import arc.graphics.Color;
import arc.graphics.g2d.*;
import arc.math.Mathf;
import arc.scene.ui.TextArea;
import arc.scene.ui.TextButton;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.util.Align;
import arc.util.Time;
import arc.util.io.Reads;
import arc.util.io.Writes;
import arc.util.pooling.Pools;
import mindustry.Vars;
import mindustry.game.Team;
import mindustry.gen.Building;
import mindustry.gen.Bullet;
import mindustry.gen.Player;
import mindustry.gen.Sounds;
import mindustry.graphics.Layer;
import mindustry.graphics.Pal;
import mindustry.type.Category;
import mindustry.ui.Fonts;
import mindustry.ui.Styles;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.world.Block;
import mindustry.world.Tile;
import mindustry.world.meta.BlockStatus;
import mindustry.world.meta.BuildVisibility;

import static mindustry.Vars.*;

public class DialogBlock extends Block {
    public DialogBlock(String name) {
        super(name);
        noUpdateDisabled = false;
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
        configurable = true;
        autoResetEnabled = false;
        drawDisabled = false;
        clipSize = 80000f;
        enableDrawStatus = true;
        saveConfig = true;
        config(String[].class, (DialogBlockBuild tile, String[] text) -> {
            if(!accessible() || text == null) return;
            if(text.length >= 1) {
                String text1 = text[0];
                tile.dialogSpeaker.ensureCapacity(text1.length());
                tile.dialogSpeaker.setLength(0);
                text1 = text1.trim();
                for (int i = 0; i < text1.length(); i++) {
                    char c = text1.charAt(i);
                    if (c == '\n') {
                        tile.dialogSpeaker.append('\n');
                    } else {
                        tile.dialogSpeaker.append(c);
                    }
                }
                tile.configTransfer[0] = text1;
            }
            if(text.length >= 2) {
                String text2 = text[1];
                tile.dialogText.ensureCapacity(text2.length());
                tile.dialogText.setLength(0);
                text2 = text2.trim();
                for (int i = 0; i < text2.length(); i++) {
                    char c = text2.charAt(i);
                    if (c == '\n') {
                        tile.dialogText.append('\n');
                    } else {
                        tile.dialogText.append(c);
                    }
                }
                tile.configTransfer[1] = text2;
            }
        });
    }

    private final int veryBig = 99999999;

    @Override
    public boolean checkForceDark(Tile tile){
        return !accessible();
    }
    public boolean accessible(){
        return !privileged || state.rules.editor || state.playtestingMap != null || state.rules.allowEditWorldProcessors;
    }

    public float interval = 1f;
    public Sound speakSound = Sounds.none;
    public Sound endSound = Sounds.none;
    public Sound startSound = Sounds.uiChat;
    public Sound tapSound = Sounds.uiButton;
    public float darkFadeTime = 20f;
    public Color darkColor1 = Color.black.cpy();
    public Color darkColor2 = Color.black.cpy().a(0f);
    public float volume = 1f;
    public TextureRegion endRegion = new TextureRegion();

    @Override
    public void load(){
        super.load();
        if(headless) return;
        endRegion = Core.atlas.find("ve-dialog-block-end");
    }

    public class DialogBlockBuild extends Building {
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

        @Override
        public BlockStatus status(){
            return enabled ? BlockStatus.noOutput : BlockStatus.logicDisable;
        }
        @Override
        public void drawStatus(){
            if(Vars.state.isEditor() || accessible()){
                float m = block.size > 1 ? 1f : 0.64f;
                float bx = x + block.size*8f/2f - 8f*m/2f, by = y - block.size*8f/2f + 8f*m/2f;
                Draw.z(71f); Draw.color(Pal.gray); Fill.square(bx, by, 2.5f*m, 45f);
                Draw.color(status().color); Fill.square(bx, by, 1.5f*m, 45f); Draw.color();
            }
        }

        private boolean lastTap = false, skipChar = false, firstTap = false;
        public StringBuilder dialogSpeaker = new StringBuilder();//0
        public StringBuilder dialogText = new StringBuilder();//1
        public int dialogIndex = 0;
        public float dialogTimer = 0;
        public float darkAlpha = 0;
        public float endTimer = 0;
        private String[] configTransfer = new String[2];

        public String dialogSpeaker(){
            String t = dialogSpeaker.toString();
            if(Core.bundle.has(t)) return Core.bundle.get(t);
            return t;
        }
        public String dialogText(){
            String t = dialogText.toString();
            if(Core.bundle.has(t)) return Core.bundle.get(t);
            return t;
        }
        public boolean autoMode(){
            return fullAutoMode() || Core.settings.getBool("ve-dialog-autoplay", false);
        }
        public boolean fullAutoMode(){
            return headless || net.active();
        }
        public char dialogChar(){
            if(dialogText.length() <= 0) return 0x0020;
            return dialogText().charAt(Mathf.clamp(dialogText().length() - dialogIndex, 0, dialogText().length() - 1));
        }
        public float speed(){
            if(!enabled || dialogIndex <= 0) return 1f;
            char t = dialogChar();
            if(InitDialogSupport.isFullWidth(t)) return 0.5f;
            return 1f;
        }
        public void speakSound(){
            if(headless || speakSound == Sounds.none) return;
            char t = dialogChar();
            if(!InitDialogSupport.isSpace(t)) speakSound.play(volume * 0.2f);
        }
        public void endSound(){
            if(headless) return;
            endSound.play(volume * 0.2f);
        }
        public void tapSound(){
            if(headless) return;
            tapSound.play(volume);
        }
        public void startSound(){
            if(headless) return;
            startSound.play(volume);
        }
        public float endTime(){
            return 120f + dialogText().length() * 1.5f;
        }
        public boolean autoEnd(){
            return autoMode() && endTimer > endTime();
        }
        //快速跳过键
        public boolean fastSkip(){
            return Core.input.alt();
        }

        @Override
        public void update(){
            super.update();
            //禁用=显示对话中
            if(!enabled && team != Team.derelict){
                if(dialogSpeaker.length() > 0 && dialogTimer <= 0 && dialogIndex >= dialogText().length()){
                    startSound();
                }
                boolean tap = false;
                if(lastTap != InitDialogSupport.tap()){
                    if(InitDialogSupport.tap()){
                        tap = true;
                    }
                    lastTap = InitDialogSupport.tap();
                }
                if(dialogIndex >= dialogText().length() && dialogIndex > 0){
                    firstTap = tap;
                }
                if(!fullAutoMode() && ((tap && !firstTap) || fastSkip())){
                    if(dialogIndex <= 0) {
                        //结束
                        enabled = true;
                        tapSound();
                    }
                    //跳过
                    if(dialogIndex > 0) {
                        endSound();
                        tapSound();
                    }
                    dialogIndex = 0;
                }
                //忽略刚触发对话时的一次点击
                if(firstTap && !tap) firstTap = false;
                //跳过方括号及其内容
                if(dialogChar() == 0x005B) skipChar = true;
                if(skipChar){
                    while(skipChar){
                        dialogIndex--;
                        if(dialogIndex <= 0) skipChar = false;
                        else if(dialogChar() == 0x005D) {
                            dialogIndex--;
                            skipChar = false;
                        }
                    }
                }
                //跳过反斜杠和后面一个字符
                if(dialogChar() == 0x005C) {
                    dialogIndex -= 2;
                }
                if(dialogIndex > 0) {
                    dialogTimer += Time.delta / speed();
                    if (dialogTimer >= interval) {
                        dialogTimer -= interval;
                        dialogIndex--;
                        if(dialogIndex > 0){
                            speakSound();
                        }else{
                            endSound();
                        }
                    }
                }
                if(dialogIndex < 0) dialogIndex = 0;
                if(dialogIndex == 0) endTimer += Time.delta;
                if(autoEnd()){
                    //自动结束
                    enabled = true;
                }
                if(darkAlpha < 0) darkAlpha = 0;
                if(darkAlpha < 1) darkAlpha += Time.delta / darkFadeTime;
            }else{
                skipChar = false;
                endTimer = 0;
                dialogTimer = 0;
                dialogIndex = dialogText().length();
                if(darkAlpha > 0) darkAlpha -= Time.delta / darkFadeTime;
            }
        }
        @Override
        public boolean shouldShowConfigure(Player player){
            return accessible();
        }
        @Override
        public String[] config(){
            return configTransfer;
        }
        @Override
        public void drawSelect(){
            if(renderer.pixelate || headless) return;
            Font font = Fonts.outline;
            GlyphLayout l = Pools.obtain(GlyphLayout.class, GlyphLayout::new);
            boolean ints = font.usesIntegerPositions();
            font.getData().setScale(1 / 4f / Scl.scl(1f));
            font.setUseIntegerPositions(false);
            String text = "<" + dialogSpeaker() + ">" + dialogText();
            l.setText(font, text, Color.white, 90f, Align.left, true);
            float offset = 1f;
            Draw.color(0f, 0f, 0f, 0.2f);
            Fill.rect(x, y - tilesize/2f - l.height/2f - offset, l.width + offset*2f, l.height + offset*2f);
            Draw.color();
            font.setColor(Color.white);
            font.draw(text, x - l.width/2f, y - tilesize/2f - offset, 90f, Align.left, true);
            font.setUseIntegerPositions(ints);
            font.getData().setScale(1f);
            Pools.free(l);
        }
        @Override
        public void draw(){
            super.draw();
            if(headless || !ui.hudfrag.shown() || team == Team.derelict) return;
            drawStatus();
            drawDark();
            if(!enabled) drawDialog();
        }
        public void drawDialog() {
            float cw = Core.camera.width;
            float ch = Core.camera.height;
            boolean mobileVertical = mobile && cw < ch;
            float scale = Core.settings.getFloat("ve-dialog-scale", 1f);
            float cx = Core.camera.position.x;
            float cy = Core.camera.position.y;
            float tx = cx - cw * 0.4f;
            float ty1 = cy - (mobileVertical ? ch * 0.1f : ch * 0.3f) + ch * 0.15f * Mathf.clamp(scale - 1, 0, 3);
            float ty2 = ty1 - ch * 0.05f * scale;
            float fontSizeBase = mobileVertical ? ch : cw;
            float rowMaxLen = mobileVertical ? cw * 0.8f : cw * 0.65f;
            Draw.z(Layer.endPixeled + 1.1f);
            Font font = Fonts.outline;

            GlyphLayout l = Pools.obtain(GlyphLayout.class, GlyphLayout::new);
            boolean ints = font.usesIntegerPositions();
            font.getData().setScale(fontSizeBase * 0.02f * scale / font.getData().lineHeight);
            font.setUseIntegerPositions(false);
            String text = dialogSpeaker();
            l.setText(font, text, Color.white, 1000000f, Align.left, false);
            Draw.color();
            Draw.alpha(1f);
            font.setColor(Color.white);
            font.draw(text, tx, ty1, 1000000f, Align.left, false);
            font.setUseIntegerPositions(ints);
            font.getData().setScale(1f);
            Pools.free(l);

            GlyphLayout l2 = Pools.obtain(GlyphLayout.class, GlyphLayout::new);
            boolean ints2 = font.usesIntegerPositions();
            font.getData().setScale(fontSizeBase * 0.02f * scale / font.getData().lineHeight);
            font.setUseIntegerPositions(false);
            String text2 = currentText(dialogIndex);
            l2.setText(font, text2, Color.white, rowMaxLen, Align.left, true);
            Draw.color();
            Draw.alpha(1f);
            font.setColor(Color.white);
            font.draw(text2, tx, ty2, rowMaxLen, Align.left, true);
            font.setUseIntegerPositions(ints2);
            font.getData().setScale(1f);
            float len = l2.width;
            float hei = l2.height;
            Pools.free(l2);

            if (dialogIndex <= 0) {
                float size = fontSizeBase * 0.03f * scale;
                float ex = tx + len + size / 2;
                float ey = ty2 - hei;
                if(autoMode()){
                    Draw.color(Color.white);
                    Draw.alpha(fullAutoMode() ? 1 : 0.75f);
                    float prog = Mathf.clamp(endTimer / endTime());
                    Fill.arc(ex, ey + size * 0.2f, size * 0.5f, prog, 90f - 360f * prog);
                }
                if (Time.time % 40f < 20f && !fullAutoMode()){
                    Draw.color();
                    Draw.rect(endRegion, ex, ey + size * 0.4f, size, size, -90f);
                }
            }

            Draw.color();
            Draw.alpha(1f);
        }
        public String currentText(int index){
            if(index <= 0) return dialogText();
            if(index >= dialogText().length()) return "";
            return dialogText().substring(0, dialogText().length() - index);
        }
        public void drawDark(){
            if(darkAlpha <= 0) return;
            float cw = Core.camera.width;
            float ch = Core.camera.height;
            boolean mobileVertical = mobile && cw < ch;
            float cx = Core.camera.position.x;
            float cy = Core.camera.position.y;
            float xl = cx - cw * 0.5f;
            float xr = cx + cw * 0.5f;
            float yd = cy - ch * 0.5f;
            float yu = cy - (mobileVertical ? 0 : ch * 0.25f);
            Draw.z(Layer.endPixeled + 1f);
            float dc1 = darkColor1.cpy().a(Mathf.clamp(darkAlpha * 0.5f)).toFloatBits();
            float dc2 = darkColor2.toFloatBits();
            Fill.quad(xl, yd, dc1, xl, yu, dc2, xr, yu, dc2, xr, yd, dc1);
        }

        @Override
        public void buildConfiguration(Table table){
            TextButton speakerButton = new TextButton(Core.bundle.format("dialogblock.editspeaker"), Styles.flatTogglet);
            speakerButton.changed(() -> {
                configTransfer[1] = dialogText.toString();
                        if (mobile) {
                            var contents = dialogSpeaker;
                            Core.input.getTextInput(new Input.TextInput() {{
                                text = contents.toString();
                                multiline = true;
                                maxLength = veryBig;
                                accepted = str -> {
                                    if (!str.contentEquals(contents)){
                                        configTransfer[0] = str;
                                        configure(configTransfer);
                                    }
                                };
                            }});
                        } else {
                            BaseDialog dialog = new BaseDialog("@dialogblock.editspeaker");
                            dialog.setFillParent(false);
                            TextArea a = dialog.cont.add(new TextArea(dialogSpeaker.toString().replace("\r", "\n"))).size(380f, 160f).get();
                            a.setFilter((textField, c) -> {
                                if (c == '\n') {
                                    int count = 0;
                                    for (int i = 0; i < textField.getText().length(); i++) {
                                        if (textField.getText().charAt(i) == '\n') {
                                            count++;
                                        }
                                    }
                                    return true;
                                }
                                return true;
                            });
                            a.setMaxLength(veryBig);
                            dialog.cont.row();
                            dialog.cont.label(() -> a.getText().length() + " / " + veryBig).color(Color.lightGray);
                            dialog.buttons.button("@ok", () -> {
                                if (!a.getText().contentEquals(dialogSpeaker)){
                                    configTransfer[0] = a.getText();
                                    configure(configTransfer);
                                }
                                dialog.hide();
                            }).size(130f, 60f);
                            dialog.update(() -> {
                                if (tile.build != this) {
                                    dialog.hide();
                                }
                            });
                            dialog.closeOnBack();
                            dialog.show();
                        }
                        deselect();
                        speakerButton.setChecked(false);
                    }
            );
            TextButton textButton = new TextButton(Core.bundle.format("dialogblock.edittext"), Styles.flatTogglet);
            textButton.changed(() -> {
                configTransfer[0] = dialogSpeaker.toString();
                        if (mobile) {
                            var contents = dialogText;
                            Core.input.getTextInput(new Input.TextInput() {{
                                text = contents.toString();
                                multiline = true;
                                maxLength = veryBig;
                                accepted = str -> {
                                    if (!str.contentEquals(contents)){
                                        configTransfer[1] = str;
                                        configure(configTransfer);
                                    }
                                };
                            }});
                        } else {
                            BaseDialog dialog = new BaseDialog("@dialogblock.edittext");
                            dialog.setFillParent(false);
                            TextArea a = dialog.cont.add(new TextArea(dialogText.toString().replace("\r", "\n"))).size(380f, 160f).get();
                            a.setFilter((textField, c) -> {
                                if (c == '\n') {
                                    int count = 0;
                                    for (int i = 0; i < textField.getText().length(); i++) {
                                        if (textField.getText().charAt(i) == '\n') {
                                            count++;
                                        }
                                    }
                                    return true;
                                }
                                return true;
                            });
                            a.setMaxLength(veryBig);
                            dialog.cont.row();
                            dialog.cont.label(() -> a.getText().length() + " / " + veryBig).color(Color.lightGray);
                            dialog.buttons.button("@ok", () -> {
                                if (!a.getText().contentEquals(dialogText)){
                                    configTransfer[1] = a.getText();
                                    configure(configTransfer);
                                }
                                dialog.hide();
                            }).size(130f, 60f);
                            dialog.update(() -> {
                                if (tile.build != this) {
                                    dialog.hide();
                                }
                            });
                            dialog.closeOnBack();
                            dialog.show();
                        }
                        deselect();
                        textButton.setChecked(false);
                    }
            );
            table.add(speakerButton).height(40f).width(140f).row();
            table.add(textButton).height(40f).width(140f);
        }
        @Override
        public boolean onConfigureBuildTapped(Building other){
            if(this == other || !accessible()){
                deselect();
                return false;
            }
            return true;
        }
        @Override
        public Graphics.Cursor getCursor(){
            return !accessible() ? Graphics.Cursor.SystemCursor.arrow : super.getCursor();
        }
        @Override
        public void write(Writes write){
            super.write(write);
            write.str(dialogSpeaker.toString());
            write.str(dialogText.toString());
        }
        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            dialogSpeaker.setLength(0);
            dialogSpeaker.append(read.str());
            dialogText.setLength(0);
            dialogText.append(read.str());
            configTransfer[0] = dialogSpeaker.toString();
            configTransfer[1] = dialogText.toString();
        }
    }
}
