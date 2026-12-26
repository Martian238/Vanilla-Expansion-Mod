package VanillaExpansion.expand.abilities;

import arc.Core;
import arc.audio.Sound;
import arc.input.KeyCode;
import arc.math.Mathf;
import mindustry.entities.abilities.Ability;
import mindustry.gen.Sounds;
import mindustry.gen.Unit;

import static mindustry.Vars.headless;
import static mindustry.Vars.state;

public class ToiletFlushAbility extends Ability {
    public ToiletFlushAbility() {
        display = false;
    }
    public float x = 0;
    public float y = -98 / 4f;
    public float radius = 2.5f;
    public Sound failSound = Sounds.shieldHit;
    @Override
    public void update(Unit u){
        if(!headless && !u.isPlayer() && !state.isPaused() && Core.input.keyTap(KeyCode.mouseLeft)){
            float bx = u.x + y * Mathf.cosDeg(u.rotation) + x * Mathf.cosDeg(u.rotation - 90);
            float by = u.y + y * Mathf.cosDeg(u.rotation - 90) - x * Mathf.cosDeg(u.rotation);
            if(Mathf.dst2(Core.input.mouseWorldX(), Core.input.mouseWorldY(), bx, by) <= radius * radius){
                if(u.shield() <= 0) {
                    u.kill();
                }else{
                    u.shieldAlpha(1f);
                    failSound.at(bx, by, 1f, 0.5f);
                }
            };
        }
    }
}
