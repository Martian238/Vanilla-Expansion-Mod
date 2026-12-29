package VanillaExpansion.content;
import VanillaExpansion.ui.VEFontIcons;
import arc.Core;
import arc.graphics.Color;
import arc.math.Mathf;
import arc.struct.Seq;
import arc.util.Log;
import arc.util.Time;
import mindustry.content.Fx;
import mindustry.content.StatusEffects;
import mindustry.entities.Effect;
import mindustry.entities.units.StatusEntry;
import mindustry.gen.Unit;
import mindustry.graphics.Pal;
import mindustry.type.StatusEffect;
import mindustry.ui.Fonts;
import mindustry.ui.Styles;
import mindustry.world.meta.Stat;
import mindustry.world.meta.StatUnit;

import static mindustry.content.StatusEffects.*;

public class VEJSStatuses {
    public static VEStatusEffect
            //环境
            blown, dusty, frozen,
            //作战
            fusing, combusting, frosted, restraints, plasma, captured, sodiumified, silverified, chargeInterrupt, watermelon, zenithShielded, pog,
            //属性
            coordinate, interrupted, resonant, dysharmony, biological,
            //隐藏
            walking, watermelonHyper, watermelonIota, chiniunInterrupted, dashing,
            drag, exhausted, fungitronFast, killed, plasmaOrange, sentryAlert, sentrySeen,
            thunderCharging, warpChargingGeneral, zentackWeakness,
            charging, suppressed, omegaWeak,
            caught, fakeBoss, chargeInterruptActive, chargeActive;
    public static void load(){
        blown = new VEStatusEffect("blown"){
            @Override
            public void reactions(Unit u){
                //风蚀-腐蚀 增伤
                reaction(u, corroded, false, false, 60f, Fx.corrosionVapor);
            }
        };
        dusty = new VEStatusEffect("dusty"){
            @Override
            public void reactions(Unit u){
                //被风蚀、潮湿单向排斥
                removeBy(u, blown);
                removeBy(u, wet);
            }
        };
        frozen = new VEStatusEffect("frozen"){
            @Override
            public void reactions(Unit u){
                //原版类不能修改，大规模霜冻可能造成卡顿
                //和除熔解的灼热系互斥
                opposite(u, burning, true, true);
                opposite(u, melting, true, true);
                //霜冻-爆炸 增伤
                //reaction(u, blasted, true, false, 18f, null);
                //霜冻-潮湿 延长霜冻
                transfer(u, wet, true, false, frozen, 120f, null);
            }
        };

        fusing = new VEStatusEffect("fusing"){
            @Override
            public void reactions(Unit u){
                //单向排斥潮湿
                opposite(u, wet, true, false);
                //熔解-油浸 造成燃烧
                reaction(u, tarred, false, false, 60f, Fx.burning, burning, 300f, null);
                //熔解-电磁束缚 造成熔化
                transfer(u, restraints, false, true, melting, 120f, null);
                //熔解和寒冷系反应变为沙尘
                transfer(u, freezing, false, true, dusty, 600f, Fx.smokeCloud);
                transfer(u, frozen, false, true, dusty, 600f, Fx.smokeCloud);
                transfer(u, frosted, false, true, dusty, 600f, Fx.smokeCloud);
            }
        };
        combusting = new VEStatusEffect("combusting"){
            @Override
            public void reactions(Unit u){
                //和潮湿、寒冷系互斥
                opposite(u, wet, true, true);
                opposite(u, freezing, true, true);
                opposite(u, frozen, true, true);
                opposite(u, frosted, true, true);
                //爆燃-燃烧 延长爆燃
                transfer(u, burning, true, false, combusting, 120f, null);
                //爆燃-油浸 延长爆燃
                reaction(u, tarred, false, false, 120f, Fx.burning, combusting, 300f, null);
                //爆燃-钠覆 延长爆燃
                reaction(u, sodiumified, true, false, 30f, Fx.burning, combusting, 300f, null);
                //爆燃-腐蚀 延长腐蚀
                reaction(u, corroded, false, false, 30f, Fx.corrosionVapor, corroded, 300f, null);
            }
        };
        frosted = new VEStatusEffect("frosted"){
            @Override
            public void reactions(Unit u){
                //和部分灼热系互斥
                opposite(u, burning, true, true);
                opposite(u, melting, true, true);
                //冰镇-爆炸 增伤
                //reaction(u, blasted, true, false, 18f, null);
                //冰镇-潮湿 延长冰镇
                transfer(u, wet, true, false, frosted, 120f, null);
                //冰镇-生物态 造成弱化
                transfer(u, biological, false, false, sapped, 300f, null);
            }
        };
        restraints = new VEStatusEffect("restraints"){
            @Override
            public void reactions(Unit u){
                //被生物态单向排斥
                removeBy(u, biological);
                //单向排斥风蚀
                opposite(u, blown, true, false);
                //电磁束缚-电击 造成麻痹
                //transfer(u, shocked, false, false, electrified, 120f, null);
            }
        };
        plasma = new VEStatusEffect("plasma-status"){
            @Override
            public void reactions(Unit u){
                //电浆-电击 延长电浆
                //transfer(u, shocked, false, false, plasma, 60f, null);
                //电浆-银覆 造成电击
                transfer(u, silverified, true, false, shocked, 10f, null);
                //电浆-油浸 造成燃烧
                reaction(u, tarred, true, false, 10f, Fx.burning, burning, 300f, null);
                //电浆-孢子减速 造成爆炸
                reaction(u, sporeSlowed, true, false, 20f, Fx.blastExplosion, blasted, 60f, null);
                //电浆-生物态 增伤
                reaction(u, biological, false, false, 300f, null);
            }
        };
        captured = new VEStatusEffect("captured"){};
        sodiumified = new VEStatusEffect("sodiumified"){
            @Override
            public void reactions(Unit u){
                //被熔化单向排斥
                removeBy(u, melting);
                //钠覆-潮湿 造成燃烧
                reaction(u, wet, false, true, 30f, Fx.burning, burning, 120f, Fx.flakExplosion);
                //钠覆-生物态 造成燃烧
                reaction(u, biological, false, true, 30f, Fx.burning, burning, 120f, Fx.flakExplosion);
            }
        };
        silverified = new VEStatusEffect("silverified"){
            @Override
            public void reactions(Unit u){
                //被熔化、熔解单向排斥
                removeBy(u, melting);
                removeBy(u, fusing);
                //单向排斥孢子减速
                opposite(u, sporeSlowed, true, false);
                //银覆-电击 增伤
                //reaction(u, shocked, false, true, 15f, null);
                //银覆-生物态 增伤
                reaction(u, biological, false, true, 35f, null);
                //银覆-潮湿 造成冻结
                transfer(u, wet, true, true, freezing, 60f, null);
            }
        };
        chargeInterrupt = new VEStatusEffect("charge-interrupt"){
            {
                color = StatusEffects.boss.color;
                reactive = true;
                generateIcons = false;
                hideDatabase = true;
            }
        };
        watermelon = new VEStatusEffect("watermelon"){
            @Override
            public void reactions(Unit u){
                //被爆燃、腐蚀单向排斥
                removeBy(u, combusting);
                removeBy(u, corroded);
                //吃瓜和寒冷系反应回血
                reaction(u, freezing, false, false, -60f, null);
                reaction(u, frozen, false, false, -60f, null);
                reaction(u, frosted, false, false, -60f, null);
            }
        };
        zenithShielded = new VEStatusEffect("zenith-shielded"){
            @Override
            public void reactions(Unit u){
                //被失谐、暴露、失衡单向排斥
                removeBy(u, dysharmony);
                removeBy(u, sentrySeen);
                removeBy(u, chiniunInterrupted);
            }
        };
        pog = new VEStatusEffect("pog"){};
        coordinate = new VEStatusEffect("coordinate"){};
        interrupted = new VEStatusEffect("interrupted"){
            @Override
            public void reactions(Unit u){
                //和协调互斥
                opposite(u, coordinate, true, true);
                //被联结单向排斥
                removeBy(u, resonant);
            }
        };
        resonant = new VEStatusEffect("resonant"){};
        dysharmony = new VEStatusEffect("dysharmony"){
            @Override
            public void reactions(Unit u){
                //和联结互斥
                opposite(u, resonant, true, true);
                //单向排斥协调
                opposite(u, coordinate, true, false);
            }
        };
        biological = new VEStatusEffect("biological"){};

        loadHiddenStatuses();
        setInstantReactions();
        setAllStats();
    }

    public static void setAllStats(){
        blown.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(corroded), false, 60f),
                new VEStatusEffect.reactionInfo(Seq.with(dusty), true, false),
                new VEStatusEffect.reactionInfo(Seq.with(restraints, captured), false, true)
        );
        dusty.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(blown, wet), false, true)
        );
        frozen.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(burning, combusting, melting), true, true),
                new VEStatusEffect.reactionInfo(Seq.with(blasted), true, 36f),
                new VEStatusEffect.reactionInfo(Seq.with(wet), frozen, 120f),
                new VEStatusEffect.reactionInfo(Seq.with(fusing), dusty, 600f),
                new VEStatusEffect.reactionInfo(Seq.with(watermelon), false, -60f)
        );
        fusing.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(wet), true, false),
                new VEStatusEffect.reactionInfo(Seq.with(tarred), false, 60f, burning, 300f),
                new VEStatusEffect.reactionInfo(Seq.with(restraints), melting, 120f),
                new VEStatusEffect.reactionInfo(Seq.with(freezing, frozen, frosted), dusty, 600f)
        );
        combusting.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(wet, freezing, frozen, frosted), true, true),
                new VEStatusEffect.reactionInfo(Seq.with(burning), combusting, 120f),
                new VEStatusEffect.reactionInfo(Seq.with(tarred), false, 120f, combusting, 300f),
                new VEStatusEffect.reactionInfo(Seq.with(sodiumified), true, 30f, combusting, 300f),
                new VEStatusEffect.reactionInfo(Seq.with(corroded), false, 30f, corroded, 300f),
                new VEStatusEffect.reactionInfo(Seq.with(watermelon), true, false)
        );
        frosted.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(burning, melting, combusting), true, true),
                new VEStatusEffect.reactionInfo(Seq.with(blasted), true, 36f),
                new VEStatusEffect.reactionInfo(Seq.with(wet), frosted, 120f),
                new VEStatusEffect.reactionInfo(Seq.with(biological), sapped, 300f),
                new VEStatusEffect.reactionInfo(Seq.with(fusing), dusty, 600f),
                new VEStatusEffect.reactionInfo(Seq.with(watermelon), false, -60f)
        );
        restraints.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(biological), false, true),
                new VEStatusEffect.reactionInfo(Seq.with(blown), true, false),
                new VEStatusEffect.reactionInfo(Seq.with(shocked), electrified, 120f),
                new VEStatusEffect.reactionInfo(Seq.with(fusing), melting, 120f)
        );
        plasma.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(shocked), plasma, 60f),
                new VEStatusEffect.reactionInfo(Seq.with(silverified), shocked, 10f),
                new VEStatusEffect.reactionInfo(Seq.with(tarred), true, 10f, burning, 300f),
                new VEStatusEffect.reactionInfo(Seq.with(sporeSlowed), true, 20f, blasted, 60f),
                new VEStatusEffect.reactionInfo(Seq.with(biological), false, 300f)
        );
        captured.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(blown), true, false)
        );
        sodiumified.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(melting), false, true),
                new VEStatusEffect.reactionInfo(Seq.with(wet, biological), true, 30f, burning, 120f),
                new VEStatusEffect.reactionInfo(Seq.with(combusting), true, 30f, combusting, 300f)
        );
        silverified.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(melting, fusing), false, true),
                new VEStatusEffect.reactionInfo(Seq.with(sporeSlowed), true, false),
                new VEStatusEffect.reactionInfo(Seq.with(shocked, biological), true, 35f),
                new VEStatusEffect.reactionInfo(Seq.with(wet), freezing, 60f),
                new VEStatusEffect.reactionInfo(Seq.with(plasma), shocked, 10f)
        );
        watermelon.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(combusting, corroded), false, true),
                new VEStatusEffect.reactionInfo(Seq.with(freezing, frozen, frosted), false, -60f)
        );
        zenithShielded.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(dysharmony), false, true)
        );
        coordinate.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(interrupted), true, true),
                new VEStatusEffect.reactionInfo(Seq.with(dysharmony), false, true)
        );
        interrupted.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(coordinate), true, true),
                new VEStatusEffect.reactionInfo(Seq.with(resonant), false, true)
        );
        resonant.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(dysharmony), true, true),
                new VEStatusEffect.reactionInfo(Seq.with(interrupted), true, false)
        );
        dysharmony.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(resonant), true, true),
                new VEStatusEffect.reactionInfo(Seq.with(coordinate, zenithShielded), true, false)
        );
        biological.infos = Seq.with(
                new VEStatusEffect.reactionInfo(Seq.with(frosted), sapped, 300f),
                new VEStatusEffect.reactionInfo(Seq.with(restraints), true, false),
                new VEStatusEffect.reactionInfo(Seq.with(plasma), false, 300f),
                new VEStatusEffect.reactionInfo(Seq.with(sodiumified), true, 30f, burning, 120f),
                new VEStatusEffect.reactionInfo(Seq.with(silverified), true, 35f)
        );
    }

    public static void loadHiddenStatuses(){
        walking = new VEStatusEffect("walking"){
            {
                hideDatabase = true;
                show = false;
            }
            @Override
            public void reactions(Unit u){
                //单向排斥风蚀、沙尘
                opposite(u, blown, true, false);
                opposite(u, dusty, true, false);
            }
        };
        watermelonHyper = new VEStatusEffect("watermelon-hyper"){{
            hideDatabase = true;
        }};
        watermelonIota = new VEStatusEffect("watermelon-iota"){{
            hideDatabase = true;
        }};
        chiniunInterrupted = new VEStatusEffect("chiniun-interrupted-status"){{
            hideDatabase = true;
        }};
        dashing = new VEStatusEffect("dashing"){{
            hideDatabase = true;
            show = false;
        }};
        drag = new VEStatusEffect("drag"){
            {
                hideDatabase = true;
                show = false;
            }
            @Override
            public void reactions(Unit u){
                //单向排斥风蚀
                opposite(u, blown, true, false);
            }
        };
        exhausted = new VEStatusEffect("exhausted"){{
            hideDatabase = true;
        }};
        fungitronFast = new VEStatusEffect("fungitron-fast"){{
            hideDatabase = true;
            show = false;
        }};
        killed = new VEStatusEffect("killed"){{
            hideDatabase = true;
            show = false;
        }};
        plasmaOrange = new VEStatusEffect("plasma-status-orange"){
            {
                hideDatabase = true;
            }
            @Override
            public void reactions(Unit u){
                //电浆-电击 延长电浆
                //transfer(u, shocked, false, false, plasma, 60f, null);
                //电浆-银覆 造成电击
                transfer(u, silverified, true, false, shocked, 10f, null);
                //电浆-油浸 造成燃烧
                reaction(u, tarred, true, false, 10f, Fx.burning, burning, 300f, null);
                //电浆-孢子减速 造成爆炸
                reaction(u, sporeSlowed, true, false, 20f, Fx.blastExplosion, blasted, 60f, null);
                //电浆-生物态 增伤
                reaction(u, biological, false, false, 300f, null);
            }
        };
        sentryAlert = new VEStatusEffect("sentry-alert"){{
            hideDatabase = true;
            show = false;
        }};
        sentrySeen = new VEStatusEffect("sentry-seen"){
            {
                hideDatabase = true;
                show = false;
            }
            @Override
            public void reactions(Unit u){
                //暴露-失衡 增伤
                reaction(u, chiniunInterrupted, false, true, 3000f, null);
            }
        };
        thunderCharging = new VEStatusEffect("thunder-charging"){{
            hideDatabase = true;
            show = false;
        }};
        warpChargingGeneral = new VEStatusEffect("warp-charging-general"){{
            hideDatabase = true;
            show = false;
        }};
        zentackWeakness = new VEStatusEffect("zentack-weakness-status"){{
            hideDatabase = true;
            show = false;
        }};
        charging = new VEStatusEffect("charging"){{
            hideDatabase = true;
            show = false;
        }};
        suppressed = new VEStatusEffect("suppressed"){{
            hideDatabase = true;
            show = false;
        }};

        omegaWeak = new VEStatusEffect("omega-weak"){{
            healthMultiplier = 0.25f;
            damageMultiplier = 0.25f;
            hideDatabase = true;
            generateIcons = false;
            show = false;
        }};
        caught = new VEStatusEffect("caught"){{
            color = Color.valueOf("ff835e");
            hideDatabase = true;
            generateIcons = false;
        }};
        fakeBoss = new VEStatusEffect("boss-fake"){{
            healthMultiplier = StatusEffects.boss.healthMultiplier;
            damageMultiplier = StatusEffects.boss.damageMultiplier;
            color = StatusEffects.boss.color;
            permanent = true;
            hideDatabase = true;
            generateIcons = false;
            show = false;
        }};
        chargeInterruptActive = new VEStatusEffect("charge-interrupt-active"){{
            color = StatusEffects.boss.color;
            hideDatabase = true;
            generateIcons = false;
            show = false;
        }};
        chargeActive = new VEStatusEffect("charge-active"){
            {
                color = StatusEffects.boss.color;
                hideDatabase = true;
                generateIcons = false;
                show = true;
            }
        };
    }

    public static void setInstantReactions(){
        frozen.customInstant = frosted.customInstant = true;
        frozen.instantReactions = frosted.instantReactions = Seq.with(
                new VEStatusEffect.InstantReaction(blasted, 36f, null, 0f, null)
        );
        restraints.customInstant = true;
        restraints.instantReactions = Seq.with(
                new VEStatusEffect.InstantReaction(shocked, 0f, electrified, 120f, null)
        );
        silverified.customInstant = true;
        silverified.instantReactions = Seq.with(
                new VEStatusEffect.InstantReaction(shocked, 15f, null, 0f, null)
        );
        plasma.customInstant = plasmaOrange.customInstant = true;
        plasma.instantReactions = Seq.with(
                new VEStatusEffect.InstantReaction(shocked, 0f, plasma, 60f, null)
        );
        plasmaOrange.instantReactions = Seq.with(
                new VEStatusEffect.InstantReaction(shocked, 0f, plasmaOrange, 60f, null)
        );
        chargeActive.customInstant = true;
        chargeActive.instantReactions = Seq.with(
                new VEStatusEffect.InstantReaction(chargeInterrupt, 0f, chargeInterruptActive, 60f, null)
        );
    }

    public static class VEStatusEffect extends StatusEffect{
        public VEStatusEffect(String name){
            super(name);
            generateIcons = false;
        }

        /*
        public String emoji(){
            return String.valueOf((char) VEFontIcons.emojiMap.get(this.name));
        }
        public int emojiChar(){
            return VEFontIcons.emojiMap.get(this.name);
        }

         */

        @Override
        public void setStats() {
            if (damageMultiplier != 1) stats.addMultModifier(Stat.damageMultiplier, damageMultiplier);
            if (healthMultiplier != 1) stats.addMultModifier(Stat.healthMultiplier, healthMultiplier);
            if (speedMultiplier != 1) stats.addMultModifier(Stat.speedMultiplier, speedMultiplier);
            if (reloadMultiplier != 1) stats.addMultModifier(Stat.reloadMultiplier, reloadMultiplier);
            if (buildSpeedMultiplier != 1) stats.addMultModifier(Stat.buildSpeedMultiplier, buildSpeedMultiplier);
            if (damage > 0) stats.add(Stat.damage, damage * 60f, StatUnit.perSecond);
            if (damage < 0) stats.add(Stat.healing, -damage * 60f, StatUnit.perSecond);

            if (intervalDamageTime > 0f && intervalDamage > 0) {
                stats.add(Stat.damage, intervalDamage);
                stats.add(Stat.frequency, 60f / intervalDamageTime, StatUnit.perSecond);
            }

            infoStats();
        }

        public void infoStats(){
            stats.add(Stat.status, t -> {
                t.clearChildren();
                t.left().defaults().left().padLeft(4);
                for (reactionInfo i : infos) {
                    t.table(Styles.grayPanel, t2 -> {
                        t2.left().defaults().left().pad(4);
                        t2.table(null, r -> {
                            r.left().defaults().left().padRight(6);
                            r.add(Core.bundle.get("stat.vestatus.other")).left();
                            for(StatusEffect s : i.other) {
                                if(s != null) {
                                    r.image(s.uiIcon).size(24).padRight(2);
                                    r.add(s.localizedName).color(Color.white).padRight(8);
                                }
                            }
                        }).growX().row();
                        t2.table(null, r -> {
                            r.left().defaults().left().padRight(6);
                            r.add(Core.bundle.get("stat.vestatus.type")).left();
                            if(i.opposite || i.removeBy){
                                if(i.opposite){
                                    if(!i.removeBy){
                                        r.add(Core.bundle.get("stat.vestatus.type.other")).padRight(8);
                                    }else{
                                        r.add(Core.bundle.get("stat.vestatus.type.both")).padRight(8);
                                    }
                                }else{
                                    r.add(Core.bundle.get("stat.vestatus.type.self")).padRight(8);
                                }
                            }else{
                                boolean two = false;
                                if(i.dps != 0){
                                    if (!i.instant) {
                                        if(i.dps > 0) {
                                            r.add(Core.bundle.format("stat.vestatus.type.dps", Mathf.round(i.dps))).padRight(8);
                                        }else{
                                            r.add(Core.bundle.format("stat.vestatus.type.healps", Mathf.round(-i.dps))).padRight(8);
                                        }
                                    }else{
                                        if(i.dps > 0) {
                                            r.add(Core.bundle.format("stat.vestatus.type.damage", Mathf.round(i.dps))).padRight(8);
                                        }else{
                                            r.add(Core.bundle.format("stat.vestatus.type.heal", Mathf.round(-i.dps))).padRight(8);
                                        }
                                    }
                                    two = true;
                                }
                                if(i.result != null) {
                                    if(two) r.add(Core.bundle.get("stat.vestatus.type.and")).padRight(8);
                                    if(i.result == self() || i.other.contains(i.result)){
                                        r.add(Core.bundle.format("stat.vestatus.type.keep", i.result.localizedName) + Core.bundle.format("stat.vestatus.type.time", Mathf.round(i.resultTime / 60f))).padRight(8);
                                    }else {
                                        r.add(Core.bundle.get("stat.vestatus.type.transfer")).padRight(8);
                                        r.image(i.result.uiIcon).size(24).padRight(2);
                                        r.add(i.result.localizedName).color(Pal.accent).padRight(8);
                                        if (!i.result.reactive) {
                                            r.add(Core.bundle.format("stat.vestatus.type.time", Mathf.round(i.resultTime / 60f))).padRight(8);
                                        }
                                    }
                                }
                            }
                        }).growX().row();
                    }).growX().pad(5).row();
                }
            });
        }

        //和reactive:true的瞬时状态反应时的信息
        public static class InstantReaction {
            public StatusEffect to = shocked;
            public float damage = 0;
            public StatusEffect transfer = null;
            public float transferTime = 0;
            public Effect effect = Fx.none;
            public InstantReaction(StatusEffect to, float damage,
                                   StatusEffect transfer, float transferTime,
                                   Effect effect){
                this.to = to;
                this.damage = damage;
                this.transfer = transfer;
                this.transferTime = transferTime;
                this.effect = effect;
            }
        }
        public Seq<InstantReaction> instantReactions = new Seq<>();
        public boolean customInstant = false;
        @Override
        public boolean applyTransition(Unit unit, StatusEffect to, StatusEntry entry, float time){
            if(customInstant){
                InstantReaction ir = instantReactions.find(i -> i.to == to);
                if(ir != null){
                    //Log.info(localizedName + " with "+to.localizedName+" transfer to "+ir.transfer.localizedName);
                    reaction(unit, this, false, false, ir.damage, ir.effect, ir.transfer, ir.transferTime, null);
                    return true;
                }
                return super.applyTransition(unit, to, entry, time);
            }
            var trans = transitions.get(to);
            if(trans != null){
                trans.handle(unit, entry, time);
                return true;
            }
            return false;
        }

        //只用于面板显示的反应信息条
        public static class reactionInfo {
            public Seq<StatusEffect> other = new Seq<>();
            //排斥对方
            public boolean opposite = false;
            //被对方排斥
            public boolean removeBy = false;
            //只反应一次
            public boolean instant = false;
            public float dps = 0;
            public StatusEffect result;
            public float resultTime = 0;

            public reactionInfo(Seq<StatusEffect> other, boolean opposite, boolean removeBy,
                                boolean instant, float dps, StatusEffect result, float resultTime) {
                this.other = other;
                this.opposite = opposite;
                this.removeBy = removeBy;
                this.instant = instant;
                this.dps = dps;
                this.result = result;
                this.resultTime = resultTime;
            }
            public reactionInfo(Seq<StatusEffect> other, boolean opposite, boolean removeBy) {
                this.other = other;
                this.opposite = opposite;
                this.removeBy = removeBy;
            }
            public reactionInfo(Seq<StatusEffect> other, boolean instant, float dps) {
                this.other = other;
                this.instant = instant;
                this.dps = dps;
            }
            public reactionInfo(Seq<StatusEffect> other, StatusEffect result, float resultTime) {
                this.other = other;
                this.result = result;
                this.resultTime = resultTime;
            }
            public reactionInfo(Seq<StatusEffect> other, boolean instant, float dps,
                                StatusEffect result, float resultTime) {
                this.other = other;
                this.instant = instant;
                this.dps = dps;
                this.result = result;
                this.resultTime = resultTime;
            }
        }
        public Seq<reactionInfo> infos = new Seq<>();

        public void reactions(Unit unit){}
        public StatusEffect self(){
            return this;
        }
        @Override
        public void update(Unit unit, StatusEntry entry){
            super.update(unit, entry);
            reactions(unit);
        }

        public void reaction(Unit unit, StatusEffect other, boolean removeOther, boolean removeSelf, float dps, Effect reactEffect, StatusEffect result, float resultTime, Effect transferEffect){
            if(unit.getDuration(other) > 0 || other == self()){
                if(dps > 0){
                    unit.damagePierce(dps * Time.delta / 60f);
                }else if(dps < 0){
                    unit.heal(dps * Time.delta / 60f);
                }
                if(reactEffect != null) reactEffect.at(unit.x + Mathf.range(unit.bounds() / 2f), unit.y + Mathf.range(unit.bounds() / 2f));
                if (result != null) {
                    if (unit.getDuration(result) > 0) {
                        unit.setDuration(result, Math.max(unit.getDuration(result), resultTime));
                    } else {
                        if (transferEffect != null)
                            transferEffect.at(unit.x + Mathf.range(unit.bounds() / 2f), unit.y + Mathf.range(unit.bounds() / 2f));
                        Time.run(0f, () -> unit.apply(result, resultTime));
                    }
                }
                if (removeOther) Time.run(0f, () -> unit.unapply(other));
                if (removeSelf) Time.run(0f, () -> unit.unapply(self()));
            }
        }
        //仅反应
        public void reaction(Unit unit, StatusEffect other, boolean removeOther, boolean removeSelf, float dps, Effect reactEffect){
            reaction(unit, other, removeOther, removeSelf, dps, reactEffect, null, 0, null);
        }
        //仅转移
        public void transfer(Unit unit, StatusEffect other, boolean removeOther, boolean removeSelf, StatusEffect result, float resultTime, Effect transferEffect){
            reaction(unit, other, removeOther, removeSelf, 0, null, result, resultTime, transferEffect);
        }
        //仅互斥
        public void opposite(Unit unit, StatusEffect other, boolean removeOther, boolean removeSelf){
            reaction(unit, other, removeOther, removeSelf, 0, null, null, 0f, null);
        }
        //仅被排斥
        public void removeBy(Unit unit, StatusEffect other){
            opposite(unit, other, false, true);
        }
    }
}
