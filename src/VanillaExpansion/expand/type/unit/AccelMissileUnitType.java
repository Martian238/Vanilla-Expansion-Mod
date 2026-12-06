package VanillaExpansion.expand.type.unit;

import mindustry.gen.Sounds;
import mindustry.type.unit.MissileUnitType;

public class AccelMissileUnitType extends MissileUnitType {
    public AccelMissileUnitType(String name) {
        super(name);
        constructor = AccelMissileUnit::new;

        accel = 0.2f;
        speed = 3;
        drag = 0.01f;
        rotateSpeed = 9f;
        strafePenalty = 0.05f;
        lifetime = 60 * 240f;
        useUnitCap = false;
        loopSound = Sounds.loopThruster;
    }
}
