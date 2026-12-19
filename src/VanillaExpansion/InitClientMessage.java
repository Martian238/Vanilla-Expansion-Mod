package VanillaExpansion;

import arc.Core;
import arc.Events;
import arc.files.Fi;
import arc.graphics.Texture;
import arc.graphics.g2d.TextureRegion;
import arc.input.KeyCode;
import arc.scene.ui.ScrollPane;
import arc.scene.ui.layout.Scl;
import arc.scene.ui.layout.Table;
import arc.util.Time;
import mindustry.game.EventType;
import mindustry.ui.dialogs.BaseDialog;

import static VanillaExpansion.InitEndfieldTitle.findPic;
import static mindustry.Vars.headless;
import static mindustry.Vars.mobile;

public class InitClientMessage {
    public static TextureRegion preview = new TextureRegion();
    public static void load(){
        if(headless) return;
        Fi root = VanillaExpansionMod.modRoot;
        Fi fi = findPic(root, "preview.png");
        if(fi == null) fi = Core.files.internal("preview.png");
        if(fi != null && fi.exists()){
            Texture tex = new Texture(fi);
            preview = new TextureRegion(tex);
        }
    }
    public final static float size = 0.5f;
    public static void init() {
        Events.on(EventType.ClientLoadEvent.class, e -> {
            Time.runTask(10f, () -> {
                if(!Core.settings.getBool("ve-client-message", true) || headless) return;
                load();
                float w = Math.min(1102f * size, Core.graphics.getWidth() / Scl.scl() * 0.9f);
                float tw = Math.min(w * 1.1f, Core.graphics.getWidth() / Scl.scl() * 0.9f);
                Table table = new Table();
                BaseDialog dialog = new BaseDialog(Core.bundle.get("setting.ve"));
                table.image(preview).size(w, w * 746f / 1102f).row();
                table.add(Core.bundle.get("clientmessage")).wrap().wrapLabel(true).width(tw).row();
                table.row();
                table.check(Core.bundle.get("clientmessage.nomore"), r -> Core.settings.put("ve-client-message", !r)).row();
                table.button(Core.bundle.get("clientmessage.hide"), dialog::hide).size(w, 50f);
                ScrollPane pane = new ScrollPane(table);
                pane.setScrollingDisabled(true, false);
                pane.setFadeScrollBars(false);
                dialog.keyDown(KeyCode.back, dialog::hide);
                dialog.keyDown(KeyCode.enter, dialog::hide);
                dialog.keyDown(KeyCode.escape, dialog::hide);
                dialog.cont.add(pane).size(tw * 1.1f, Core.graphics.getHeight() / Scl.scl() * 0.8f).row();
                dialog.show();
            });
        });
    }
}
