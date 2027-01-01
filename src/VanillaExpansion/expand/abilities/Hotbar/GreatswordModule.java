package VanillaExpansion.expand.abilities.Hotbar;
import VanillaExpansion.content.CustomItem;
import VanillaExpansion.content.GreatswordItem;
import VanillaExpansion.content.GreatswordSkill;
import VanillaExpansion.expand.graphics.SwordTrailRenderer;
import VanillaExpansion.expand.abilities.HotbarAbility;
import arc.Core;
import arc.files.Fi;
import arc.graphics.Texture;
import arc.graphics.g2d.TextureRegion;
import arc.input.KeyCode;
import arc.math.Mathf;
import arc.struct.IntSet;
import arc.util.Time;
import mindustry.Vars;
import mindustry.entities.Units;
import mindustry.gen.Unit;
import mindustry.type.StatusEffect;
public class GreatswordModule implements HotbarItemModule {
    private GreatswordItem activeSword;
    private boolean swordSwinging;
    private boolean swordWindingUp;          //是否处于蓄力阶段
    private float swordWindupTimer;          //蓄力计时
    private float swordSwingTimer;
    private float swordCooldownTimer;
    private float swordSwingAngle;
    private int swordSwingDir = 1;
    private int nextSwordDir = 1;
    private float[] skillCooldowns = new float[0];
    private IntSet swordHitIds = new IntSet();
    public StatusEffect noBuildStatus = new StatusEffect("greatsword-nobuild"){{buildSpeedMultiplier = 0f;}};
    public GreatswordModule(){}
    @Override
    public boolean supports(CustomItem item){return item instanceof GreatswordItem;}
    @Override
    public GreatswordItem getActiveItem(){return activeSword;}
    //预留方法(可能会删)
    public GreatswordItem getActiveSword(){return activeSword;}
    public boolean isSwordSwinging(){return swordSwinging;}
    public boolean isWindingUp(){return swordSwinging && swordWindingUp;}
    public int getSwordSwingDirection(){return swordSwingDir;}
    public float getSwordWindupProgress(){if(!swordSwinging || !swordWindingUp || activeSword == null){return 0f;}return Mathf.clamp(swordWindupTimer / Math.max(activeSword.swordWindupTime, 0.001f));}
    public float getSkillCooldown(int index){if(index < 0 || index >= skillCooldowns.length){return 0f;}return skillCooldowns[index];}
    //结束
    public float getSwordBladeRelative(){
        if(!swordSwinging || activeSword == null){
            return 0f;
        }
        float arc = activeSword.swordArc;
        float windupArc = Math.max(activeSword.swordWindupArc, 0f);
        if(swordWindingUp){
            float wp = Mathf.clamp(swordWindupTimer / Math.max(activeSword.swordWindupTime, 0.001f));
            return -arc * 0.5f - windupArc * wp;
        }
        float p = Mathf.clamp(swordSwingTimer / Math.max(activeSword.swordSwingTime, 0.001f));
        float curve = applySwingCurve(p, activeSword.swordSwingCurve);
        return -arc * 0.5f - windupArc + (arc + windupArc) * curve;
    }
    public float getSwordSwingProgress(){
        if(!swordSwinging || activeSword == null || swordWindingUp){
            return 0f;
        }
        float p = Mathf.clamp(swordSwingTimer / Math.max(activeSword.swordSwingTime, 0.001f));
        return applySwingCurve(p, activeSword.swordSwingCurve);
    }
    public float getSwordTrailAlpha(){
        if(!swordSwinging || activeSword == null || swordWindingUp){
            return 0f;
        }
        float fade = Math.max(activeSword.swordTrailFade, 0f);
        if(swordSwingTimer <= activeSword.swordSwingTime || fade <= 0f){
            return swordSwingTimer <= activeSword.swordSwingTime + fade ? 1f : 0f;
        }
        return 1f - Mathf.clamp((swordSwingTimer - activeSword.swordSwingTime) / fade);
    }
    private static float applySwingCurve(float p, float curve){
        p = Mathf.clamp(p);
        if(curve <= 0f){
            return p;
        }
        float k = 1f + curve;
        return 1f - Mathf.pow(1f - p, k);
    }
    @Override
    public void apply(Unit unit, CustomItem item){
        GreatswordItem sword = (GreatswordItem) item;
        activeSword = sword;
        skillCooldowns = new float[sword.skills.size];
        swordSwinging = false;
        swordWindingUp = false;
        swordWindupTimer = 0f;
        swordSwingTimer = 0f;
        swordCooldownTimer = 0f;
        swordSwingDir = 1;
        nextSwordDir = 1;
        swordHitIds.clear();
        unit.apply(noBuildStatus, 60f);
    }
    @Override
    public void revoke(Unit unit){
        if(activeSword != null && swordSwinging){
            activeSword.onSwingEnd(unit);
        }
        if(activeSword != null){
            unit.unapply(noBuildStatus);
        }
        activeSword = null;
        swordSwinging = false;
        swordWindingUp = false;
        swordWindupTimer = 0f;
        swordSwingTimer = 0f;
        swordCooldownTimer = 0f;
        swordSwingAngle = 0f;
        swordSwingDir = 1;
        nextSwordDir = 1;
        skillCooldowns = new float[0];
        swordHitIds.clear();
    }
    @Override
    public void update(Unit unit){
        if(activeSword == null){
            return;
        }
        unit.apply(noBuildStatus, 60f);
        float delta = Time.delta;
        if(swordCooldownTimer > 0f){
            swordCooldownTimer = Math.max(0f, swordCooldownTimer - delta);
        }
        for(int i = 0; i < skillCooldowns.length; i++){
            if(skillCooldowns[i] > 0f){
                skillCooldowns[i] = Math.max(0f, skillCooldowns[i] - delta);
            }
        }
        if(swordSwinging){
            if(swordWindingUp){
                swordWindupTimer += delta;
                if(swordWindupTimer >= activeSword.swordWindupTime){
                    swordWindingUp = false;
                    swordWindupTimer = activeSword.swordWindupTime;
                    swordSwingTimer = 0f;
                }
            }else{
                float duration = Math.max(activeSword.swordSwingTime, 0.001f);
                float previous = Mathf.clamp(swordSwingTimer / duration);
                swordSwingTimer += delta;
                float current = Mathf.clamp(swordSwingTimer / duration);

                float prevCurve = applySwingCurve(previous, activeSword.swordSwingCurve);
                float currCurve = applySwingCurve(current, activeSword.swordSwingCurve);

                boolean authority = !Vars.net.active() || Vars.net.server();
                if(authority && previous < 1f && current > previous){
                    hitGreatswordSweep(unit, activeSword, prevCurve, currCurve);
                }

                if(swordSwingTimer >= duration + Math.max(activeSword.swordTrailFade, 0f)){
                    swordSwinging = false;
                    swordWindingUp = false;
                    swordWindupTimer = 0f;
                    swordSwingTimer = 0f;
                    activeSword.onSwingEnd(unit);
                }
            }
        }else if(swordCooldownTimer <= 0f && unit.isShooting()){
            startSwordSwing(unit, activeSword);
        }
        if(!Vars.headless && activeSword.skills.size > 0 && Vars.player != null && Vars.player.unit() == unit
                && Core.input != null && Core.input.keyTap(KeyCode.r)){
            requestSkill(unit, 0, unit.aimX, unit.aimY);
        }
    }

    private void startSwordSwing(Unit unit, GreatswordItem sword){
        float dx = unit.aimX - unit.x;
        float dy = unit.aimY - unit.y;
        swordSwingAngle = dx * dx + dy * dy > 0.0001f
                ? Mathf.atan2(dy, dx) * Mathf.radiansToDegrees
                : unit.rotation;
        swordSwingDir = nextSwordDir;
        nextSwordDir = -nextSwordDir;

        swordSwingTimer = 0f;
        swordWindupTimer = 0f;
        swordWindingUp = sword.swordWindupTime > 0f;
        swordSwinging = true;
        swordHitIds.clear();
        swordCooldownTimer = Math.max(sword.swordCooldown,
                sword.swordWindupTime + sword.swordSwingTime + Math.max(sword.swordTrailFade, 0f));
        sword.onSwingStart(unit);
    }
    private void hitGreatswordSweep(Unit unit, GreatswordItem sword, float previousCurve, float currentCurve){
        float arc = Mathf.clamp(sword.swordArc, 1f, 359f);
        float windupArc = Math.max(sword.swordWindupArc, 0f);
        float totalArc = arc + windupArc;
        float startOffset = -arc * 0.5f - windupArc;

        float from = startOffset + totalArc * Mathf.clamp(previousCurve);
        float to = startOffset + totalArc * Mathf.clamp(currentCurve);
        float searchRadius = sword.swordRange + 64f;

        Units.nearbyEnemies(unit.team, unit.x, unit.y, searchRadius, target -> {
            if(!sword.canHit(unit, target)){return;}
            float dx = target.x - unit.x;
            float dy = target.y - unit.y;
            float distance = Mathf.sqrt(dx * dx + dy * dy);
            if(distance < 0.001f || distance > sword.swordRange + target.hitSize() * 0.5f){return;}
            float relative = Mathf.mod(Mathf.atan2(dy, dx) * Mathf.radiansToDegrees
                    - swordSwingAngle + 180f, 360f) - 180f;
            float directed = relative * swordSwingDir;
            float halfAngle = 0f;
            if(directed < startOffset - halfAngle || directed > startOffset + totalArc + halfAngle){return;}
            if(directed + halfAngle < from || directed - halfAngle > to){return;}
            if(!swordHitIds.add(target.id)){return;}
            //真实伤害
            float realDamage = sword.swordDamage * unit.damageMultiplier();
            if(realDamage > 0f){
                target.health -= realDamage;
                if(target.health <= 0f){
                    target.health = 0f;
                    target.kill();
                }
            }
            if(sword.swordKnockback > 0f){
                float invDistance = 1f / distance;
                target.vel.x += dx * invDistance * sword.swordKnockback;
                target.vel.y += dy * invDistance * sword.swordKnockback;
            }
            if(sword.swordStatus != null && Mathf.chance(sword.swordStatusChance)){
                target.apply(sword.swordStatus, sword.swordStatusDuration);
            }
            sword.onSweepHit(unit, target);
        });
    }
    @Override
    public boolean requestSkill(Unit unit, int skillIndex, float aimX, float aimY){
        if(unit == null || unit.dead() || activeSword == null || !finite(aimX) || !finite(aimY)){
            return false;
        }
        if(skillIndex < 0 || skillIndex >= activeSword.skills.size){
            return false;
        }
        GreatswordSkill skill = activeSword.skills.get(skillIndex);
        if(skillCooldowns.length <= skillIndex || skillCooldowns[skillIndex] > 0f
                || !skill.canCast(unit, activeSword, aimX, aimY)){
            return false;
        }
        if(Vars.net.active() && !Vars.net.server()){
            skillCooldowns[skillIndex] = Math.max(skill.cooldown(), 0f);
            HotbarAbility.HotbarSkillRequestPacket req = new HotbarAbility.HotbarSkillRequestPacket();
            req.unitId = unit.id;
            req.skillIndex = skillIndex;
            req.aimX = aimX;
            req.aimY = aimY;
            Vars.net.send(req, true);
            return true;
        }
        return performSkill(unit, skillIndex, aimX, aimY);
    }
    @Override
    public boolean performSkill(Unit unit, int skillIndex, float aimX, float aimY){
        GreatswordItem sword = activeSword;
        if(sword == null || skillIndex < 0 || skillIndex >= sword.skills.size
                || skillIndex >= skillCooldowns.length || skillCooldowns[skillIndex] > 0f || unit.dead()){
            return false;
        }
        GreatswordSkill skill = sword.skills.get(skillIndex);
        if(!skill.canCast(unit, sword, aimX, aimY)){
            return false;
        }
        skillCooldowns[skillIndex] = Math.max(skill.cooldown(), 0f);
        skill.cast(unit, sword, aimX, aimY);
        if(!Vars.headless){
            displaySkill(unit, skillIndex, aimX, aimY);
        }
        if(Vars.net.active() && Vars.net.server()){
            HotbarAbility.HotbarSkillVisualPacket p = new HotbarAbility.HotbarSkillVisualPacket();
            p.unitId = unit.id;
            p.skillIndex = skillIndex;
            p.aimX = aimX;
            p.aimY = aimY;
            Vars.net.send(p, true);
        }
        return true;
    }
    @Override
    public void displaySkill(Unit unit, int skillIndex, float aimX, float aimY){
        GreatswordItem sword = activeSword;
        if(sword == null || skillIndex < 0 || skillIndex >= sword.skills.size){
            return;
        }
        sword.skills.get(skillIndex).displayCast(unit, sword, aimX, aimY);
    }
    @Override
    public void draw(Unit unit){
        if(!swordSwinging || activeSword == null){
            return;
        }
        //拖尾
        SwordTrailRenderer.draw(unit, activeSword, swordSwingAngle, swordSwingDir,
                getSwordSwingProgress(), getSwordTrailAlpha());
        //剑本体
        SwordTrailRenderer.drawSword(unit, activeSword, swordSwingAngle, swordSwingDir,
                getSwordBladeRelative());
    }
    @Override
    public void reset(){
        activeSword = null;
        swordSwinging = false;
        swordWindingUp = false;
        swordWindupTimer = 0f;
        swordSwingTimer = 0f;
        swordCooldownTimer = 0f;
        swordSwingAngle = 0f;
        swordSwingDir = 1;
        nextSwordDir = 1;
        skillCooldowns = new float[0];
        swordHitIds.clear();
    }
    @Override
    public void copyTo(HotbarItemModule target){
        if(!(target instanceof GreatswordModule other)){
            return;
        }
        other.activeSword = this.activeSword;
        other.swordSwinging = this.swordSwinging;
        other.swordWindingUp = this.swordWindingUp;
        other.swordWindupTimer = this.swordWindupTimer;
        other.swordSwingTimer = this.swordSwingTimer;
        other.swordCooldownTimer = this.swordCooldownTimer;
        other.swordSwingAngle = this.swordSwingAngle;
        other.swordSwingDir = this.swordSwingDir;
        other.nextSwordDir = this.nextSwordDir;
        other.skillCooldowns = this.skillCooldowns.clone();
        other.swordHitIds = new IntSet();
        other.swordHitIds.addAll(this.swordHitIds);
    }
    private static boolean finite(float value){
        return !Float.isNaN(value) && !Float.isInfinite(value);
    }
    //雷霆递归查找
    public static Fi findSwordTexture(Fi dir){
        if(dir == null || !dir.exists() || !dir.isDirectory()){
            return null;
        }
        for(Fi f : dir.list()){
            if(f.isDirectory()){
                Fi found = findSwordTexture(f);
                if(found != null){
                    return found;
                }
            }else if(f.name().equals("test-greatsword-sword.png")){
                return f;
            }
        }
        return null;
    }
    public static void loadSwordTexture(Fi modRoot){
        if(Vars.headless || modRoot == null){
            return;
        }
        //Log.info("modRoot path: " + modRoot.path() + ", exists=" + modRoot.exists() + ", isDir=" + modRoot.isDirectory());
        Fi swordFi = findSwordTexture(modRoot);
        if(swordFi != null){
            Texture tex = new Texture(swordFi);
            SwordTrailRenderer.setSwordRegion(new TextureRegion(tex));
            //Log.info("Loaded greatsword sword texture: " + swordFi.path());
        }else{
            //Log.warn("Greatsword sword texture not found under modRoot: " + modRoot.path());
        }
    }
}
