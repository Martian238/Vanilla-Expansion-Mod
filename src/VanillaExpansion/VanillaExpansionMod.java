package VanillaExpansion;
import VanillaExpansion.content.*;
import VanillaExpansion.effects.OneBitRenderer;
import VanillaExpansion.expand.abilities.Hotbar.GreatswordModule;
import VanillaExpansion.expand.abilities.HotbarAbility;
import VanillaExpansion.expand.abilities.WarpAbility;
import VanillaExpansion.expand.graphics.LensShockwaveFX;
import VanillaExpansion.expand.graphics.VECacheLayer;
import VanillaExpansion.expand.graphics.VEShaders;
import VanillaExpansion.expand.input.VEInputHandler;
import VanillaExpansion.expand.type.unit.UnitEventUpdateManager;
import VanillaExpansion.expand.ui.AchievementTestUI;
import VanillaExpansion.expand.ui.AchievementUI;
import VanillaExpansion.expand.ui.HotbarUI;
import VanillaExpansion.expand.world.block.RectangleBlock;
import VanillaExpansion.expand.world.block.defense.ShieldArcUnitPowerTurret;
import VanillaExpansion.expand.world.block.distribution.ParcelNetwork;
import VanillaExpansion.ui.VEFonts;
import VanillaExpansion.ui.VEStyles;
import VanillaExpansion.ui.bossrush.BossRushRegistry;
import arc.Events;
import arc.files.Fi;
import arc.graphics.Color;
import arc.graphics.g2d.Font;
import arc.scene.ui.Label;
import arc.scene.ui.layout.Table;
import arc.util.Log;
import arc.util.Time;
import mindustry.Vars;
import mindustry.editor.MapResizeDialog;
import mindustry.game.EventType;
import mindustry.mod.Mod;
import mindustry.ui.Fonts;
import mindustry.ui.dialogs.BaseDialog;
import mindustry.world.Block;
import java.util.Arrays;
import static arc.Core.settings;
import static mindustry.Vars.*;
public class VanillaExpansionMod extends Mod {
    public static Fi modRoot;
    private final boolean textTest = false;
    public static HotbarUI HotbarUI = new HotbarUI();
    public static MultiCrafterPayloadFragment payloadFragment;
    static {
        Team2Loader.load();
        MapResizeDialog.minSize = 5;
        MapResizeDialog.maxSize = 1000;
        Vars.maxSchematicSize = 600;
        if (!Vars.headless) {
            Vars.renderer.maxZoom = 25f;
            Vars.renderer.minZoom = 0.2f;
        }
    }
    @Override
    public void init() {
        mindustry.net.Net.registerPacket(WarpAbility.WarpRequestPacket::new);
        mindustry.net.Net.registerPacket(WarpAbility.WarpEffectPacket::new);
        mindustry.net.Net.registerPacket(HotbarAbility.HotbarSelectPacket::new);
        mindustry.net.Net.registerPacket(HotbarAbility.HotbarSkillRequestPacket::new);
        mindustry.net.Net.registerPacket(HotbarAbility.HotbarSkillVisualPacket::new);
        ParcelNetwork.register();
        LensShockwaveFX.init();
        Events.on(EventType.ClientLoadEvent.class, e -> {
            if(!Vars.mobile){
                control.setInput(new VEInputHandler());
            }
            if(textTest) {
                Time.runTask(10f, () -> {
                    BaseDialog dialog = new BaseDialog("VEFonts测试");
                    Font veFont = VEFonts.novo != null ? VEFonts.novo : Fonts.def;
                    Label veFontLabel = new Label("VEFonts Test Text - Novo Custom Font", new Label.LabelStyle(veFont, Color.white));
                    dialog.cont.add(veFontLabel).row();
                    dialog.cont.button("关闭", dialog::hide).size(100f, 50f);
                    dialog.show();
                });
            }
            HotbarUI.init();
            AchievementUI.init();
            //AchievementTestUI.init();//成就测试UI
            //new HotbarDebugUI().init();//狗屎调试UI,会导致内存疯涨
            BossRushRegistry.register();
        });
        // 等待 UI 就绪
        Events.run(EventType.Trigger.uiDrawBegin, () -> {
            if (payloadFragment == null) {
                Table itemInv = ui.hudGroup.find("inventory");
                if (itemInv != null) {
                    payloadFragment = new MultiCrafterPayloadFragment();
                    payloadFragment.build(itemInv.parent);
                }
            }
        });
        // 每帧更新
        Events.run(EventType.Trigger.update, () -> {
            //VEDebugHook.register();//狗屎调试UI,会导致内存疯涨
            if (payloadFragment != null) {
                Table itemInv = ui.hudGroup.find("inventory");
                payloadFragment.table.visible = itemInv != null && itemInv.visible && !state.isMenu();
                payloadFragment.rebuild();
            }
            if (VanillaExpansion.expand.ui.HotbarUI.instance != null) {
                VanillaExpansion.expand.ui.HotbarUI.instance.updateVisibility();
            }
            AchievementUI.update();
            AchievementTestUI.update();
        });
        //加载你屏障炮台的abilities
        if (content != null) {
            for (Block b : Vars.content.blocks()) {
                if (b instanceof ShieldArcUnitPowerTurret t) {
                    t.setupShieldUnitAbilities();
                }
            }
        }
        //加载一次轨道打击的纹理
        if (!Vars.headless) {
            CustomFx.load();
        }
        //全图腐蚀处理
        InitCorrosion.init();
        //铁堡垒生成
        InitFerricFortress.init();
        if (!Vars.headless) {
            //开屏信息
            InitClientMessage.init();
            //雷霆大字系统
            InitEndfieldTitle.init();
            //黑白闪屏渲染
            OneBitRenderer.init();
            //手机点击
            InitDialogSupport.init();
        }


        //加载设置
        if(!headless){
            Events.on(EventType.ClientLoadEvent.class, e -> {
                VESettings.loadUI();
                VEStyles.load();
            });
        }
        //单位事件更新重置
        Events.on(EventType.WorldLoadBeginEvent.class, e -> {
            UnitEventUpdateManager.clear();
        });

        Events.on(EventType.ClientLoadEvent.class, e -> {
            //VEFontIcons.load();
            Time.runTask(50f, () -> {
                // 神秘启动成就
                /*
                AchievementRegistry.register(
                        "first-launch",// 存档 id
                        "achievement.first-launch.name",// 名称key
                        "achievement.first-launch.desc",// 描述key
                        new arc.scene.style.TextureRegionDrawable(Core.atlas.find("ve-team-projector-crux-glow")),
                        3
                );
                 */
                // 启动即解锁
                //AchievementRegistry.unlock("first-launch");
                VEAchievements.load();
            });
        });
        /*
        ContextFactory.initGlobal(new SecureContextFactory());

        Events.on(EventType.ClientLoadEvent.class, e -> {
            try{
                java.lang.reflect.Field scopeField = mindustry.mod.Mods.class.getDeclaredField("scope");
                scopeField.setAccessible(true);
                Scriptable scope = (Scriptable) scopeField.get(Vars.mods);
                if(scope != null){
                    scope.delete("Packages");
                    scope.delete("java");
                }
            }catch(Exception ignored){}
        });
        */
    }
    @Override
    public void loadContent(){
        modRoot = Vars.mods.getMod(VanillaExpansionMod.class).root;
        EntityRegister.load();
        RectangleBlock.registerRectangleTile();
        VEShaders.load();
        VECacheLayer.init();
        //VanillaExpansion.effects.SpecialDeathEffects.load();
        //VanillaExpansion.expand.special.SpecialContent.load();
        VEJSItems.load();
        VEItems.load();
        VEJSLiquids.load();
        VELiquids.load();
        VEJSStatuses.load();
        VanillaExpansion.content.VEUnitTypes.load();
        VEJSBlocks.load();
        VEBlocks.load();
        VEEnvironBlocks.load();
        VEJSUnitTypes.load();
        VEJSPlanets.load();
        VEJSSectors.load();
        VEPlanets.load();
        //VETechTree.load();
        VEFonts.loadFonts();
        //VEModifiedUnitTypes.load();
        VESettings.load();

        //大剑贴图给SwordTrailRenderer类(为什么要这样做)
        GreatswordModule.loadSwordTexture(modRoot);

        Fi root = Vars.mods.getMod(VanillaExpansionMod.class).root;
        Log.info("Mod assets: " + Arrays.toString(root.list()));
        String locale = settings.getString("locale", "en");
        Log.info("Locale : " + locale);
    }
}
