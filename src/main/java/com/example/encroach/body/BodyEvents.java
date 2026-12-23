package com.example.encroach.body;

import com.example.encroach.BodyConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.network.BodyPayloads;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.joml.Vector3f;

/**
 * 부위 피격 이벤트 연결: 피해 → 부위 (플레이어는 바닐라 체력을 부위 합으로 다시 맞춤), 회복 → 부위에 나눔,
 * 매 틱: 밖에서 바뀐 체력 맞추기 · 출혈 · 수술 뒤 최대 체력 회복 · 다리/팔/복부 효과 · 화면에 보냄.
 */
public final class BodyEvents {
    private BodyEvents() {}
    static final ResourceLocation LEG_SPEED = EncroachMod.id("body_legs"), LEG_JUMP = EncroachMod.id("body_jump"),
            ARM_SPEED = EncroachMod.id("body_arms"), ARM_MINE = EncroachMod.id("body_arms_mine"), MOB_LEG = EncroachMod.id("body_mob_legs"), MOB_ARM = EncroachMod.id("body_mob_arms");

    public static void init() {
        NeoForge.EVENT_BUS.addListener(BodyEvents::onDamage);
        NeoForge.EVENT_BUS.addListener(BodyEvents::onHeal);
        NeoForge.EVENT_BUS.addListener(BodyEvents::onPlayerTick);
        NeoForge.EVENT_BUS.addListener(BodyEvents::onEntityTick);
        NeoForge.EVENT_BUS.addListener(BodyEvents::onLogin);
        NeoForge.EVENT_BUS.addListener(BodyEvents::onUseFinish);
        NeoForge.EVENT_BUS.addListener(BodyEvents::onUseStart);
        NeoForge.EVENT_BUS.addListener(BodyEvents::onStartTracking);
    }

    // ================================================================== 피해
    static void onDamage(LivingDamageEvent.Pre e) {
        LivingEntity t = e.getEntity();
        if (t.level().isClientSide || e.getNewDamage() <= 0 || !Body.tracked(t)) return;
        if (e.getSource().is(Body.BLEEDING)) return;                                             // 출혈 · 부위 사망은 이미 부위에 반영됨
        if (e.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_INVULNERABILITY)) return;   // 공허 · /kill · 세계 경계: 바닐라 그대로
        BodyState s = Body.state(t);
        Body.Kind k; BodyPart part;
        if (s.pendingTick == t.level().getGameTime() && s.pendingKind >= 0) {                     // 총알 이벤트가 미리 정함
            k = Body.Kind.values()[s.pendingKind]; part = BodyPart.of(s.pendingPart);
        } else { k = BodyHit.kind(e.getSource()); part = BodyHit.part(t, e.getSource(), k); }
        s.pendingKind = -1;
        float dmg = e.getNewDamage();
        if (t instanceof Player p) {
            Body.refreshMax(p, s);
            if (k == Body.Kind.MELEE && part != null && !p.isCreative() && Bite.rolls(e.getSource().getEntity(), p)) Bite.record(s, part);   // 물린 상처 (12/11)
            boolean dead = Body.hit(p, s, part, dmg * (float) (double) BodyConfig.DAMAGE_SCALE.get(), k);
            if (dead) { e.setNewDamage(p.getHealth() + 1000); return; }
            float target = Body.derived(p, s);
            if (target > p.getHealth()) { p.setHealth(target); e.setNewDamage(0); }     // 어긋나 있던 체력: 부위 기준으로
            else e.setNewDamage(p.getHealth() - target);
            s.lastHealth = target;
        } else {
            Body.refreshMax(t, s);                                                                 // 몹 최대 체력이 바뀌었으면(예: NPC 체력 변경 #289) 부위도 비율대로
            boolean dead = Body.hit(t, s, part, dmg, k);
            if (dead) e.setNewDamage(t.getHealth() + 1000);
            mobMods(t, s);
        }
    }

    // ================================================================== 회복 (플레이어): 바닐라 회복 → 부위에 나눔
    static void onHeal(LivingHealEvent e) {
        if (!(e.getEntity() instanceof Player p) || p.level().isClientSide || !Body.tracked(p)) return;
        BodyState s = Body.state(p);
        float a = e.getAmount() * Body.perHealth(p, s) * (float) (double) BodyConfig.REGEN_MUL.get();
        Body.healSpread(s, a, BodyConfig.REGEN_BLACKED.get());
        e.setCanceled(true);
        Body.syncHealth(p, s);
    }

    // ================================================================== 플레이어 틱
    static void onPlayerTick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p) || !Body.tracked(p) || !p.isAlive()) return;
        BodyState s = Body.state(p);
        long now = p.level().getGameTime();
        for (BodyPart v : new BodyPart[]{BodyPart.HEAD, BodyPart.THORAX})                       // 불사의 토템 등으로 살아남음: 머리 · 흉부를 조금 살림
            if (s.blacked(v)) { s.hp[v.ordinal()] = Math.max(1, s.max[v.ordinal()] * 0.1F); s.dirty = true; s.lastHealth = -1; }
        // 밖에서 바뀐 체력 (명령어 · 다른 모드의 setHealth): 줄면 나눠 깎고, 늘면 나눠 회복
        float h = p.getHealth();
        if (s.lastHealth >= 0 && Math.abs(h - s.lastHealth) > 0.01F) {
            float per = Body.perHealth(p, s);
            if (h < s.lastHealth) {
                if (Body.distribute(s, (s.lastHealth - h) * per)) { kill(p, s); return; }
            } else Body.healSpread(s, (h - s.lastHealth) * per, false);
            Body.syncHealth(p, s);
        } else if (s.lastHealth < 0) Body.syncHealth(p, s);
        boolean survival = !p.isCreative() && !p.isSpectator();
        if (now % 20 == 0) {
            Body.refreshMax(p, s);
            if (survival && bleed(p, s)) { kill(p, s); return; }
            recoverMax(s);
            Bite.tick(s);                                                                          // 물린 상처 나이 먹기 (12/11)
            Bite.broadcast(p, s, false);
            if (survival && s.dirty) Body.syncHealth(p, s);
        }
        boolean painless = p.hasEffect(ModEffects.PAINLESS);
        // 다리: 골절 · 마비면 달리기 못 함 (골절은 무통 중엔 가능)
        int legFr = 0, legBl = 0, armBad = 0;
        for (BodyPart q : new BodyPart[]{BodyPart.LEFT_LEG, BodyPart.RIGHT_LEG}) { if (s.blacked(q)) legBl++; else if (s.has(s.fracture, q)) legFr++; }
        for (BodyPart q : new BodyPart[]{BodyPart.LEFT_ARM, BodyPart.RIGHT_ARM}) if (s.blacked(q) || s.has(s.fracture, q)) armBad++;
        boolean legRun = BodyConfig.LEG_RUN.get();
        if (survival && p.isSprinting() && (legBl > 0 || legFr > 0 && !legRun && BodyConfig.NO_SPRINT_FRACTURE.get() && !painless)) p.setSprinting(false);
        if (survival && legRun) legRun(p, s, legFr > 0 && legBl == 0 && p.isSprinting() && (p.onGround() || s.legRunTold), painless, now);
        if (now % 10 == 0) {
            double slow = Math.min(0.85, legFr * BodyConfig.LEG_FRACTURE_SLOW.get() + legBl * BodyConfig.LEG_BLACKED_SLOW.get());
            mod(p.getAttribute(Attributes.MOVEMENT_SPEED), LEG_SPEED, survival ? -slow : 0);
            mod(p.getAttribute(Attributes.JUMP_STRENGTH), LEG_JUMP, survival ? -Math.min(0.9, (legFr + legBl) * BodyConfig.LEG_JUMP.get()) : 0);
            mod(p.getAttribute(Attributes.ATTACK_SPEED), ARM_SPEED, survival ? -Math.min(0.9, armBad * BodyConfig.ARM_ATTACK_SPEED.get()) : 0);
            mod(p.getAttribute(Attributes.BLOCK_BREAK_SPEED), ARM_MINE, survival ? -Math.min(0.9, armBad * BodyConfig.ARM_MINING.get()) : 0);
            if (survival && s.blacked(BodyPart.STOMACH)) p.causeFoodExhaustion((float) (BodyConfig.STOMACH_EXHAUST.get() / 2));
        }
        if (s.dirty && now % 2 == 0) send(p, s);
    }
    /** 요구 #234 골절된 다리로 달리기: 그 다리 체력이 닳음(유지선 아래 느리게 · 진통제 느리게 · 빠른 달리기 빠르게), 0 에서 멈춤(마비, 다른 부위로 안 넘어감).
     *  걸으면 안 닳음. 앓는 소리(소리만 — 감염체는 듣지 않음). 화면 문구는 띄우지 않음(직접 겪으며 알게). */
    static void legRun(ServerPlayer p, BodyState s, boolean running, boolean painless, long now) {
        if (!running) { s.legRunTold = false; s.groanT = 0; return; }
        s.legRunTold = true;                                                                 // 화면 문구 없음 — 통증 연출로만 알림
        if (!painless && BodyConfig.LEG_RUN_GROAN.get() > 0 && ++s.groanT >= BodyConfig.LEG_RUN_GROAN.get()) {
            s.groanT = 0;
            p.level().playSound(null, p.getX(), p.getY(), p.getZ(), net.minecraft.sounds.SoundEvents.PLAYER_HURT, net.minecraft.sounds.SoundSource.PLAYERS,
                    0.45F, 0.62F + p.getRandom().nextFloat() * 0.12F);
        }
        if (now % 10 != 0) return;                                                         // 0.5초마다 깎음
        boolean fast = com.example.encroach.survival.Survival.fastRunning(p);
        boolean changed = false;
        for (BodyPart q : new BodyPart[]{BodyPart.LEFT_LEG, BodyPart.RIGHT_LEG}) {
            if (s.blacked(q) || !s.has(s.fracture, q)) continue;
            int i = q.ordinal();
            double rate = BodyConfig.LEG_RUN_DRAIN.get();
            boolean low = s.ratio(q) < BodyConfig.LEG_RUN_LOW.get();
            if (low) rate *= BodyConfig.LEG_RUN_LOW_MUL.get();
            if (painless) rate *= BodyConfig.LEG_RUN_PK_MUL.get();
            if (fast) rate *= BodyConfig.LEG_RUN_FAST_MUL.get();
            float d = (float) (rate * 0.5);
            if (d <= 0) continue;
            s.hp[i] = Math.max(0, s.hp[i] - d);
            changed = true;
            if (s.hp[i] <= 0) p.setSprinting(false);
        }
        if (changed) { s.dirty = true; Body.syncHealth(p, s); }
    }

    static void kill(ServerPlayer p, BodyState s) {
        s.dirty = true;
        p.hurt(Body.bleeding(p.serverLevel()), p.getHealth() + p.getAbsorptionAmount() + 1000);
    }
    /** 1초마다 출혈 — 죽으면 true */
    static boolean bleed(LivingEntity e, BodyState s) {
        if (s.lightBleed == 0 && s.heavyBleed == 0) return false;
        boolean dead = false;
        float lb = (float) (double) BodyConfig.LB_DRAIN.get(), hb = (float) (double) BodyConfig.HB_DRAIN.get();
        ServerLevel sl = (ServerLevel) e.level();
        for (BodyPart q : BodyPart.ALL) {
            boolean heavy = s.has(s.heavyBleed, q), light = s.has(s.lightBleed, q);
            if (!heavy && !light) continue;
            float d = heavy ? hb : lb;
            if (!(e instanceof Player)) d *= (float) (double) BodyConfig.MOB_BLEED_MUL.get();
            d *= com.example.encroach.artifact.Artifacts.bleedMul(e);                 // 핏빛 호박: 출혈 절반 (12/8)
            dead |= Body.damagePart(s, q, d);
            double y = e.getY() + e.getBbHeight() * (q == BodyPart.HEAD ? 0.9 : q.leg() ? 0.25 : 0.6);
            sl.sendParticles(new DustParticleOptions(new Vector3f(0.55F, 0.02F, 0.02F), heavy ? 1.4F : 0.9F),
                    e.getX(), y, e.getZ(), heavy ? 6 : 2, e.getBbWidth() * 0.25, 0.1, e.getBbWidth() * 0.25, 0.02);
        }
        return dead;
    }
    static void recoverMax(BodyState s) {
        float per = (float) (BodyConfig.SURGERY_RECOVER.get() / 60.0);
        for (int i = 0; i < BodyPart.N; i++) if (s.maxLoss[i] > 0) { s.maxLoss[i] = Math.max(0, s.maxLoss[i] - per); s.dirty = true; }
    }
    static void mod(AttributeInstance a, ResourceLocation id, double v) {
        if (a == null) return;
        AttributeModifier m = a.getModifier(id);
        if (v == 0) { if (m != null) a.removeModifier(id); return; }
        if (m != null && Math.abs(m.amount() - v) < 1e-4) return;
        a.removeModifier(id);
        a.addTransientModifier(new AttributeModifier(id, v, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    /** 플레이어 화면에 상태 보내기 */
    public static void send(ServerPlayer p, BodyState s) {
        s.dirty = false;
        CompoundTag t = s.sync();
        t.putInt("contusionLeft", (int) Math.max(0, s.contusionUntil - p.level().getGameTime()));
        t.putInt("bitePack", Bite.packed(s));
        t.putIntArray("biteNext", Bite.nextLeft(s));
        PacketDistributor.sendToPlayer(p, new BodyPayloads.State(t));
    }
    static void onLogin(PlayerEvent.PlayerLoggedInEvent e) {
        if (e.getEntity() instanceof ServerPlayer p && Body.tracked(p)) { BodyState s = Body.state(p); s.lastHealth = -1; s.dirty = true; Bite.broadcast(p, s, true); }
    }
    /** 다른 플레이어가 보이기 시작함 → 그 사람의 물린 상처 모양을 보냄 (12/11) */
    static void onStartTracking(PlayerEvent.StartTracking e) {
        if (e.getEntity() instanceof ServerPlayer viewer && e.getTarget() instanceof ServerPlayer target) Bite.sendTo(viewer, target);
    }

    // ================================================================== 치료 아이템을 다 씀 (플레이어 · 아이템을 실제로 '사용'하는 생물)
    /** 잠식 의료품(encroach_gun:*): 고칠 곳(출혈 · 골절)이 없으면 쓰기 시작을 막음 — 요구 #304 */
    static void onUseStart(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Start e) {
        LivingEntity u = e.getEntity();
        if (!Body.tracked(u)) return;
        String k = Medical.key(e.getItem());
        if (k == null || !k.startsWith("encroach_gun:")) return;
        Medical.Def d = Medical.def(k);
        if (d == null || Medical.canTreat(u, d)) return;
        e.setCanceled(true);
        if (u instanceof ServerPlayer p) p.displayClientMessage(net.minecraft.network.chat.Component.translatable("body.encroach.nothing_to_treat").withStyle(net.minecraft.ChatFormatting.GRAY), true);
    }

    static void onUseFinish(net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent.Finish e) {
        LivingEntity u = e.getEntity();
        if (u.level().isClientSide || !Body.tracked(u)) return;
        java.util.List<BodyPart> done = new java.util.ArrayList<>();
        if (!Medical.applyStack(u, e.getItem(), done) || !(u instanceof ServerPlayer p)) return;
        if (!done.isEmpty()) {
            net.minecraft.network.chat.MutableComponent c = net.minecraft.network.chat.Component.empty();
            for (int k = 0; k < done.size(); k++) { if (k > 0) c.append(", "); c.append(net.minecraft.network.chat.Component.translatable("body.encroach.part." + done.get(k).key())); }
            p.displayClientMessage(net.minecraft.network.chat.Component.translatable("body.encroach.treated", c).withStyle(net.minecraft.ChatFormatting.GREEN), true);
        }
    }

    // ================================================================== 인간형 몹: 출혈 · 팔다리 약화 (한 번이라도 맞아 상태가 붙은 몹만)
    static void onEntityTick(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof Mob m) || m.level().isClientSide || !m.hasData(Body.BODY) || !m.isAlive()) return;
        if ((m.tickCount + m.getId()) % 20 != 0 || !Body.on()) return;
        BodyState s = Body.state(m);
        if (s.lightBleed == 0 && s.heavyBleed == 0) return;
        float before = s.sumHp();
        boolean dead = bleed(m, s);
        float lost = before - s.sumHp();
        ServerLevel sl = (ServerLevel) m.level();
        if (dead) m.hurt(Body.bleeding(sl), m.getHealth() + 1000);
        else if (lost > 0) { m.invulnerableTime = 0; m.hurt(Body.bleeding(sl), lost); }
        mobMods(m, s);
    }
    static void mobMods(LivingEntity m, BodyState s) {
        int legs = (s.blacked(BodyPart.LEFT_LEG) ? 1 : 0) + (s.blacked(BodyPart.RIGHT_LEG) ? 1 : 0);
        int arms = (s.blacked(BodyPart.LEFT_ARM) ? 1 : 0) + (s.blacked(BodyPart.RIGHT_ARM) ? 1 : 0);
        mod(m.getAttribute(Attributes.MOVEMENT_SPEED), MOB_LEG, -Math.min(0.85, legs * BodyConfig.MOB_LEG_SLOW.get()));
        mod(m.getAttribute(Attributes.ATTACK_DAMAGE), MOB_ARM, -Math.min(0.9, arms * BodyConfig.MOB_ARM_WEAK.get()));
    }
}
