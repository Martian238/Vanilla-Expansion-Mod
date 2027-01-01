package VanillaExpansion.expand.world.block.sandbox;

import arc.Core;
import arc.graphics.Color;
import arc.graphics.g2d.Draw;
import arc.graphics.g2d.Fill;
import arc.graphics.g2d.Font;
import arc.graphics.g2d.GlyphLayout;
import arc.scene.ui.layout.Scl;
import arc.util.Align;
import arc.util.pooling.Pools;
import mindustry.core.UI;
import mindustry.type.Category;
import mindustry.ui.Fonts;
import mindustry.world.blocks.logic.MessageBlock;
import mindustry.world.meta.BuildVisibility;

import static mindustry.Vars.renderer;
import static mindustry.Vars.tilesize;

public class ConstantDisplayMessageBlock extends MessageBlock {
    public ConstantDisplayMessageBlock(String name){
        super(name);
        category = Category.logic;
        buildVisibility = BuildVisibility.sandboxOnly;
        privileged = true;
        targetable = false;
        drawDisabled = false;
    }
    public class ConstantDisplayMessageBuild extends MessageBuild {
        @Override
        public void drawSelect(){}
        @Override
        public void draw(){
            super.draw();
            if(renderer.pixelate || !enabled) return;
            Font font = Fonts.outline;
            GlyphLayout l = Pools.obtain(GlyphLayout.class, GlyphLayout::new);
            boolean ints = font.usesIntegerPositions();
            font.getData().setScale(1 / 4f / Scl.scl(1f));
            font.setUseIntegerPositions(false);
            String text = message == null || message.length() == 0 ? "[lightgray]" + Core.bundle.get("empty") : UI.formatIcons(message.toString());
            l.setText(font, text, Color.white, 90f, Align.left, true);
            float offset = 1f;
            Draw.color(0f, 0f, 0f, 0.2f);
            Fill.rect(x, y - offset, l.width + offset*2f, l.height + offset*2f);
            Draw.color();
            font.setColor(message.length() == 0 ? Color.lightGray : Color.white);
            font.draw(text, x - l.width/2f, y + l.height/2f - offset, 90f, Align.left, true);
            font.setUseIntegerPositions(ints);
            font.getData().setScale(1f);
            Pools.free(l);
        }
    }
}
