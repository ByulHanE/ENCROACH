package com.example.encroach.core;

import com.example.encroach.AlpConfig;
import com.example.encroach.EncroachMod;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.effect.MyceliumEffect;
import com.example.encroach.entity.infected.AlpMiteEntity;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import com.example.encroach.entity.npc.PmcEntity;
import com.example.encroach.item.ModItems;
import com.example.encroach.network.MobPayloads;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.FloatTag;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.npc.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.attachment.AttachmentType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.tick.EntityTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;
import org.joml.Vector3f;

import java.util.*;
import java.util.function.Supplier;

/**
 * 알프 기생 (숙주 데이터). 플레이어 · NPC(PMC · 주민) 목덜미에 붙은 진드기 수와 붙은 시간 → 단계 1~4.
 *  1 가려움(구속 I, 가끔 목 긁기로 손 멈춤) · 2 역행(+허기 I, 이동 키 반전) · 3 악몽(+나약함 I, 반전 잦음, 1분마다 감염 15%) · 4 말라 감(+최대 체력 −4, 35%)
 *  - 숙주 스스로는 못 뗌. 다른 사람이 웅크리고 우클릭을 누르고 있으면 떼기 진행 (핀셋 절반, NPC 동료 2초) — 1초마다 발악 굴림
 *  - 떼면 제거 순간 단계가 30초 유지('알프의 흔적') → 10초마다 한 단계씩 내려감
 *  - 클라이언트에는 MobPayloads 로 숙주 · 떼는 사람에게 상태를 보냄 (렌더 레이어 · 키 반전 · 화면 효과 · 진행 막대)
 */
public final class AlpParasite {
    private AlpParasite() {}
    private static final DustParticleOptions BLOOD = new DustParticleOptions(new Vector3f(0.5F, 0.02F, 0.05F), 1.0F);
    private static final net.minecraft.resources.ResourceLocation DRAIN = EncroachMod.id("alp_drain");

    public static final class State implements INBTSerializable<CompoundTag> {
        public final List<Float> mites = new ArrayList<>();       // 마리별 붙은 시간(틱, 가속 반영)
        public int traceStage, traceT;                             // 떼어 낸 뒤 흔적
        int revLeft, revNext = -1, scratchNext = -1, infectT, syncT;
        boolean warnSent;
        // 떼기 (저장 안 함)
        UUID remover; int progress, need; long lastPing; Vec3 startPos; boolean tweezers;
        int lastStage;

        public boolean active() { return !mites.isEmpty() || traceStage > 0; }
        public float maxTime() { float m = 0; for (float f : mites) m = Math.max(m, f); return m; }
        public int stage() { return mites.isEmpty() ? traceStage : stageOf(maxTime()); }
        public boolean reversing() { return revLeft > 0; }

        @Override public CompoundTag serializeNBT(HolderLookup.Provider p) {
            CompoundTag t = new CompoundTag();
            ListTag l = new ListTag(); for (float f : mites) l.add(FloatTag.valueOf(f));
            t.put("Mites", l); t.putInt("TraceStage", traceStage); t.putInt("TraceT", traceT);
            return t;
        }
        @Override public void deserializeNBT(HolderLookup.Provider p, CompoundTag t) {
            mites.clear();
            for (Tag x : t.getList("Mites", Tag.TAG_FLOAT)) mites.add(((FloatTag) x).getAsFloat());
            traceStage = t.getInt("TraceStage"); traceT = t.getInt("TraceT");
        }
    }

    public static final DeferredRegister<AttachmentType<?>> ATTACHMENTS = DeferredRegister.create(NeoForgeRegistries.ATTACHMENT_TYPES, EncroachMod.MOD_ID);
    public static final Supplier<AttachmentType<State>> DATA = ATTACHMENTS.register("alp", () -> AttachmentType.serializable(State::new).build());

    public static void init(IEventBus modBus) {
        ATTACHMENTS.register(modBus);
        NeoForge.EVENT_BUS.addListener(AlpParasite::onTick);
        NeoForge.EVENT_BUS.addListener(AlpParasite::onInteract);
        NeoForge.EVENT_BUS.addListener(AlpParasite::onUseFinish);
        NeoForge.EVENT_BUS.addListener(AlpParasite::onSelfTry);
    }

    public static int stageOf(float ticks) {
        float sec = ticks / 20F;
        return sec >= AlpConfig.STAGE4.get() ? 4 : sec >= AlpConfig.STAGE3.get() ? 3 : sec >= AlpConfig.STAGE2.get() ? 2 : 1;
    }
    /** 사람(플레이어 · PMC · 주민)만 숙주가 됨 */
    public static boolean canHost(LivingEntity e) {
        if (e == null || !e.isAlive() || InfectedHumanEntity.isInfected(e)) return false;
        if (e instanceof Player p) return !p.isCreative() && !p.isSpectator();
        return e instanceof PmcEntity || e instanceof AbstractVillager;
    }
    public static State get(LivingEntity e) { return e.getData(DATA); }
    public static boolean has(LivingEntity e) { return e.hasData(DATA) && get(e).active(); }

    /** 진드기가 붙음 (최대 수 넘으면 false) */
    public static boolean attach(LivingEntity host, float time) {
        if (!canHost(host)) return false;
        State s = get(host);
        if (s.mites.size() >= AlpConfig.MAX_PER_HOST.get()) return false;
        boolean first = s.mites.isEmpty();
        s.mites.add(time);
        s.traceStage = 0; s.traceT = 0;
        if (first) { s.revNext = -1; s.scratchNext = -1; s.infectT = 0; }
        host.setData(DATA, s);
        host.level().playSound(null, host.getX(), host.getEyeY(), host.getZ(), SoundEvents.SILVERFISH_AMBIENT, SoundSource.HOSTILE, 0.6F, 1.6F);
        if (time == 0 && host.getRandom().nextDouble() < AlpConfig.BITE_INFECT.get()) MyceliumEffect.stack(host);     // 물림
        if (host instanceof Player p) p.displayClientMessage(Component.translatable("message.encroach.alp.latched"), true);
        sync(host, s, null);
        return true;
    }

    // ================================================================ 매 틱 (숙주)
    private static void onTick(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof LivingEntity host) || !(host.level() instanceof ServerLevel sl) || !host.hasData(DATA)) return;
        State s = get(host);
        if (!s.active()) { clearDrain(host); return; }
        if (!host.isAlive()) { s.mites.clear(); s.traceStage = 0; clearDrain(host); sync(host, s, null); return; }
        long now = sl.getGameTime();
        int st;
        if (!s.mites.isEmpty()) {
            float rate = (float) ((1 + AlpConfig.EXTRA_SPEED.get() * (s.mites.size() - 1)) * (host.isSleeping() ? AlpConfig.SLEEP_MULT.get() : 1));
            for (int i = 0; i < s.mites.size(); i++) s.mites.set(i, s.mites.get(i) + rate);
            st = s.stage();
            if (st == 1 && --s.scratchNext <= 0) {                                         // 1단계: 목 긁기 (0.5초 손 멈춤)
                if (s.scratchNext == 0) scratch(host, s);
                s.scratchNext = 20 * (AlpConfig.SCRATCH_MIN.get() + host.getRandom().nextInt(Math.max(1, AlpConfig.SCRATCH_MAX.get() - AlpConfig.SCRATCH_MIN.get() + 1)));
            }
            if (st >= 3 && ++s.infectT >= 1200) {                                          // 1분마다 감염 굴림
                s.infectT = 0;
                if (host.getRandom().nextDouble() < (st >= 4 ? AlpConfig.INFECT_4.get() : AlpConfig.INFECT_3.get())) MyceliumEffect.stack(host);
            }
            tickRemoval(sl, host, s, st, now);
            if (!s.mites.isEmpty()) npcHelp(sl, host, s, now);
        } else {                                                                           // 알프의 흔적: 유지 → 10초마다 한 단계씩
            if (--s.traceT <= 0) { s.traceStage--; s.traceT = AlpConfig.TRACE_STEP.get(); }
            st = s.traceStage;
        }
        if (st <= 0) { clearDrain(host); s.revLeft = 0; sync(host, s, null); return; }
        tickReverse(host, s, st);
        if (host.tickCount % 20 == 0) effects(host, s, st);
        if (st != s.lastStage || ++s.syncT >= 20) { s.lastStage = st; s.syncT = 0; sync(host, s, null); }
    }

    private static void effects(LivingEntity host, State s, int st) {
        var type = s.mites.isEmpty() ? ModEffects.ALP_TRACE : ModEffects.ALP_RIDE;
        host.addEffect(new MobEffectInstance(type, 50, st - 1, true, false, true));
        host.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 50, 0, true, false, false));
        if (st >= 2) host.addEffect(new MobEffectInstance(MobEffects.HUNGER, 50, 0, true, false, false));
        if (st >= 3) host.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 50, 0, true, false, false));
        var hp = host.getAttribute(Attributes.MAX_HEALTH);
        if (hp != null) {
            if (st >= 4 && !hp.hasModifier(DRAIN)) hp.addTransientModifier(new AttributeModifier(DRAIN, -AlpConfig.MAX_HP_LOSS.get(), AttributeModifier.Operation.ADD_VALUE));
            else if (st < 4) clearDrain(host);
            if (host.getHealth() > host.getMaxHealth()) host.setHealth(host.getMaxHealth());
        }
    }
    private static void clearDrain(LivingEntity host) { var hp = host.getAttribute(Attributes.MAX_HEALTH); if (hp != null && hp.hasModifier(DRAIN)) hp.removeModifier(DRAIN); }

    /** 2단계부터 이동 키 반전: 시작 1초 전 경고 (화면 가장자리 붉게 · 우는 소리) */
    private static void tickReverse(LivingEntity host, State s, int st) {
        if (st < 2) { s.revLeft = 0; return; }
        int[] r = AlpConfig.rev(st);
        var rnd = host.getRandom();
        if (s.revLeft > 0) {
            s.revLeft--;
            if (host instanceof Mob m && host.tickCount % 10 == 0) {                        // NPC 숙주: 이동을 반대로 비틀고 조준이 흔들림
                m.getNavigation().stop();
                Vec3 look = m.getLookAngle();
                m.setDeltaMovement(m.getDeltaMovement().add(-look.x * 0.12, 0, -look.z * 0.12));
                m.setYRot(m.getYRot() + (rnd.nextFloat() - 0.5F) * 40);
            }
            if (s.revLeft == 0) { s.revNext = 20 * (r[0] + rnd.nextInt(Math.max(1, r[1] - r[0] + 1))); sync(host, s, null); }
            return;
        }
        if (s.revNext < 0) s.revNext = 20 * (r[0] + rnd.nextInt(Math.max(1, r[1] - r[0] + 1)));
        s.revNext--;
        if (s.revNext == 20) {
            host.level().playSound(null, host.getX(), host.getEyeY(), host.getZ(), SoundEvents.SILVERFISH_AMBIENT, SoundSource.HOSTILE, 0.9F, 0.6F);
            CompoundTag w = new CompoundTag(); w.putBoolean("warn", true);
            sync(host, s, w);
        }
        if (s.revNext <= 0) { s.revLeft = 20 * (r[2] + rnd.nextInt(Math.max(1, r[3] - r[2] + 1))); s.revNext = -1; sync(host, s, null); }
    }
    private static void scratch(LivingEntity host, State s) {
        host.swing(InteractionHand.MAIN_HAND, true);
        if (host instanceof Player p) p.stopUsingItem();
        CompoundTag t = new CompoundTag(); t.putBoolean("scratch", true);
        sync(host, s, t);
    }

    // ================================================================ 떼어 내기
    /** 다른 플레이어가 숙주에게 웅크리고 우클릭 (누르고 있으면 4틱마다 반복) */
    private static void onInteract(PlayerInteractEvent.EntityInteract e) {
        if (e.getLevel().isClientSide || e.getHand() != InteractionHand.MAIN_HAND || !e.getEntity().isShiftKeyDown()) return;
        if (!(e.getTarget() instanceof LivingEntity host) || !has(host) || get(host).mites.isEmpty()) return;
        ping(host, e.getEntity(), e.getEntity().getMainHandItem().is(ModItems.TWEEZERS.get()), false);
        e.setCanceled(true); e.setCancellationResult(InteractionResult.SUCCESS);
    }
    /** 숙주 스스로 핀셋을 써 봄 → 실패 */
    private static void onSelfTry(PlayerInteractEvent.RightClickItem e) {
        if (e.getLevel().isClientSide || !e.getItemStack().is(ModItems.TWEEZERS.get())) return;
        if (has(e.getEntity()) && !get(e.getEntity()).mites.isEmpty())
            e.getEntity().displayClientMessage(Component.translatable("message.encroach.alp.self"), true);
    }
    public static void ping(LivingEntity host, LivingEntity remover, boolean tweezers, boolean npc) {
        State s = get(host);
        long now = host.level().getGameTime();
        if (s.remover == null || !s.remover.equals(remover.getUUID()) || now - s.lastPing > 8) {
            s.remover = remover.getUUID(); s.progress = 0; s.startPos = host.position(); s.tweezers = tweezers;
            s.need = npc ? AlpConfig.REMOVE_NPC.get() : tweezers ? AlpConfig.REMOVE_TWEEZERS.get() : AlpConfig.REMOVE_TICKS.get();
            if (host instanceof Player p) p.displayClientMessage(Component.translatable("message.encroach.alp.removing", remover.getDisplayName()), true);
        }
        s.lastPing = now;
    }
    private static void tickRemoval(ServerLevel sl, LivingEntity host, State s, int st, long now) {
        if (s.remover == null) return;
        Entity re = sl.getEntity(s.remover);
        if (!(re instanceof LivingEntity remover) || !remover.isAlive() || now - s.lastPing > 6 || remover.distanceTo(host) > 3.5) { endRemoval(host, s, re); return; }
        if (s.startPos != null && host.position().distanceTo(s.startPos) > 1.0) { s.progress = 0; s.startPos = host.position(); }   // 1칸 이상 벗어나면 초기화
        Vec3 mv = host.getDeltaMovement();
        if (mv.horizontalDistanceSqr() < 0.0025) s.progress++;                             // 숙주가 움직이면 멈춤
        if (st >= 3) s.revLeft = Math.max(s.revLeft, 20);                                  // 3단계 이상: 떼는 동안 반전 강제
        if (s.progress > 0 && s.progress % 20 == 0) struggle(sl, host, remover, s, st);
        if (s.remover == null) return;
        if (s.progress >= s.need) { finish(sl, host, remover, s, st); return; }
        if (now % 2 == 0) progressTo(host, remover, s);
    }
    private static void struggle(ServerLevel sl, LivingEntity host, LivingEntity remover, State s, int st) {
        double mult = (st >= 3 ? AlpConfig.STAGE3_MULT.get() : 1) * (s.tweezers ? AlpConfig.TWEEZERS_MULT.get() : 1);
        double r = host.getRandom().nextDouble();
        host.level().playSound(null, host.getX(), host.getEyeY(), host.getZ(), SoundEvents.SILVERFISH_HURT, SoundSource.HOSTILE, 0.6F, 1.5F);
        if (r < AlpConfig.THRASH.get() * mult) {                                           // 몸부림
            s.progress = Math.max(1, s.progress - (int) (s.need * 0.15));
            host.hurt(host.damageSources().generic(), 1);
            CompoundTag t = new CompoundTag(); t.putBoolean("shake", true);
            if (remover instanceof ServerPlayer rp) PacketDistributor.sendToPlayer(rp, new MobPayloads.Data(withId(t, host)));
        } else if (r < (AlpConfig.THRASH.get() + AlpConfig.BITE.get()) * mult) {           // 손을 물음 → 10% 옮겨 붙음
            remover.hurt(host.damageSources().generic(), 2);
            sl.sendParticles(BLOOD, remover.getX(), remover.getY() + remover.getBbHeight() * 0.6, remover.getZ(), 6, 0.2, 0.2, 0.2, 0);
            if (host.getRandom().nextDouble() < AlpConfig.JUMP.get() && canHost(remover) && get(remover).mites.size() < AlpConfig.MAX_PER_HOST.get()) {
                int i = maxIndex(s);
                float time = s.mites.remove(i);
                endRemoval(host, s, remover);
                attach(remover, time);
                if (remover instanceof Player p) p.displayClientMessage(Component.translatable("message.encroach.alp.jumped"), true);
                if (s.mites.isEmpty()) { s.traceStage = 0; sync(host, s, null); }
            }
        }
    }
    private static int maxIndex(State s) { int b = 0; for (int i = 1; i < s.mites.size(); i++) if (s.mites.get(i) > s.mites.get(b)) b = i; return b; }
    private static void finish(ServerLevel sl, LivingEntity host, LivingEntity remover, State s, int st) {
        s.mites.remove(maxIndex(s));
        Vec3 n = AlpMiteEntity.neck(host);
        sl.sendParticles(BLOOD, n.x, n.y, n.z, 16, 0.12, 0.12, 0.12, 0);                    // 손에서 터짐
        sl.playSound(null, n.x, n.y, n.z, SoundEvents.SLIME_SQUISH_SMALL, SoundSource.HOSTILE, 0.8F, 1.6F);
        if (host.getRandom().nextDouble() < AlpConfig.CARCASS.get())
            sl.addFreshEntity(new ItemEntity(sl, remover.getX(), remover.getY() + 0.5, remover.getZ(), new ItemStack(ModItems.ALP_CARCASS.get())));
        if (s.tweezers && remover instanceof Player p) p.getMainHandItem().hurtAndBreak(1, p, net.minecraft.world.entity.EquipmentSlot.MAINHAND);
        if (s.mites.isEmpty()) { s.traceStage = st; s.traceT = AlpConfig.TRACE_HOLD.get(); }
        CompoundTag t = new CompoundTag(); t.putBoolean("burst", true);
        endRemoval(host, s, remover);
        sync(host, s, t);
        if (remover instanceof Player p) p.displayClientMessage(Component.translatable("message.encroach.alp.removed"), true);
        if (host instanceof Player p) p.displayClientMessage(Component.translatable("message.encroach.alp.removed_self"), true);
    }
    private static void endRemoval(LivingEntity host, State s, Entity remover) {
        s.remover = null; s.progress = 0;
        CompoundTag t = new CompoundTag(); t.putFloat("prog", -1);
        if (remover instanceof ServerPlayer rp) PacketDistributor.sendToPlayer(rp, new MobPayloads.Data(withId(t, host)));
        if (host instanceof ServerPlayer hp) PacketDistributor.sendToPlayer(hp, new MobPayloads.Data(withId(t.copy(), host)));
    }
    private static void progressTo(LivingEntity host, LivingEntity remover, State s) {
        CompoundTag t = new CompoundTag(); t.putFloat("prog", s.progress / (float) Math.max(1, s.need));
        if (remover instanceof ServerPlayer rp) PacketDistributor.sendToPlayer(rp, new MobPayloads.Data(withId(t, host)));
        if (host instanceof ServerPlayer hp) PacketDistributor.sendToPlayer(hp, new MobPayloads.Data(withId(t.copy(), host)));
    }
    /** NPC 동료(PMC 분대): 전투 중이 아니고 6칸 안이면 와서 떼어 줌 */
    private static void npcHelp(ServerLevel sl, LivingEntity host, State s, long now) {
        if (s.remover != null && now - s.lastPing <= 6) {
            if (sl.getEntity(s.remover) instanceof PmcEntity pm && pm.distanceTo(host) <= 2.2) ping(host, pm, false, true);
            return;
        }
        if (host.tickCount % 10 != 0) return;
        double R = AlpConfig.NPC_HELP.get();
        if (R <= 0) return;
        for (PmcEntity pm : sl.getEntitiesOfClass(PmcEntity.class, host.getBoundingBox().inflate(R), p -> p != host && p.isAlive() && p.getTarget() == null && !has(p))) {
            if (!friendly(pm, host, now)) continue;
            if (pm.distanceTo(host) > 2.0) { pm.getNavigation().moveTo(host, 1.1); continue; }
            pm.getLookControl().setLookAt(host);
            ping(host, pm, false, true);
            return;
        }
    }
    private static boolean friendly(PmcEntity pm, LivingEntity host, long now) {
        var sq = pm.squad();
        if (host instanceof PmcEntity hp) return sq != null && sq == hp.squad();
        if (host instanceof Player p) return sq == null ? pm.civilian() : !sq.hostileTo(p, now);
        return pm.civilian();
    }

    // ================================================================ 해독제 · 동기화
    private static void onUseFinish(LivingEntityUseItemEvent.Finish e) {
        if (e.getEntity().level().isClientSide || !(e.getItem().getItem() instanceof com.example.encroach.item.AntidoteItem)) return;
        LivingEntity u = e.getEntity();
        if (!u.hasData(DATA)) return;
        State s = get(u);
        if (s.mites.isEmpty() && s.traceStage > 0) s.traceT = Math.min(s.traceT, AlpConfig.TRACE_ANTIDOTE.get());   // 유지 시간 줄임
    }
    private static CompoundTag withId(CompoundTag t, Entity host) { t.putString("k", "alp"); t.putInt("id", host.getId()); return t; }
    /** 숙주 · 숙주를 보는 플레이어에게 상태 (렌더 레이어 · 키 반전 · 화면 효과) */
    public static void sync(LivingEntity host, State s, CompoundTag extra) {
        if (host.level().isClientSide) return;
        CompoundTag t = extra != null ? extra : new CompoundTag();
        t.putInt("n", s.mites.size()); t.putInt("st", s.stage()); t.putBoolean("rev", s.reversing()); t.putBoolean("str", s.remover != null);
        t.putBoolean("trace", s.mites.isEmpty() && s.traceStage > 0);
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(host, new MobPayloads.Data(withId(t, host)));
    }
}
