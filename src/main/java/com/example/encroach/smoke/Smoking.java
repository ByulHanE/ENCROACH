package com.example.encroach.smoke;

import com.example.encroach.EncroachMod;
import com.example.encroach.SmokeConfig;
import com.example.encroach.item.ModItems;
import com.example.encroach.network.MobPayloads;
import com.example.encroach.sound.ModSounds;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 담배 피우기 (서버가 시간표를 진행): 시작 · 개비/불 소모 · 소리 · 꽁초 던지기 · 중단.
 * 클라에는 MobPayloads k="smoke" {id, st 시작 시각, n 모금, m 성냥?, o 중단 시각(-1)} 또는 {id, end} 를 보내고,
 * 클라(SmokeClient)는 같은 시간표로 1인칭 손 · 소품 · 3인칭 입 담배 · 연기를 그림.
 */
@EventBusSubscriber(modid = EncroachMod.MOD_ID)
public final class Smoking {
    private Smoking() {}

    private static final class S {
        long start, abort = -1; int puffs, slot, extra; boolean match;
    }
    private static final Map<UUID, S> ACTIVE = new HashMap<>();
    /** 클라 쪽 피우는 중인 플레이어 (SmokeClient 가 채움) */
    public static final Set<Integer> CLIENT_BUSY = new HashSet<>();

    public static boolean busy(Player p) { return p.level().isClientSide ? CLIENT_BUSY.contains(p.getId()) : ACTIVE.containsKey(p.getUUID()); }

    /** 가진 불: 라이터 / 성냥 (설정에 따라 순서) */
    public static ItemStack fire(Player p) {
        ItemStack lighter = null, match = null;
        for (ItemStack s : p.getInventory().items) {
            if (lighter == null && s.is(ModItems.LIGHTER.get())) lighter = s;
            if (match == null && s.is(ModItems.MATCHES.get())) match = s;
        }
        for (ItemStack s : p.getInventory().offhand) {
            if (lighter == null && s.is(ModItems.LIGHTER.get())) lighter = s;
            if (match == null && s.is(ModItems.MATCHES.get())) match = s;
        }
        if (lighter != null && match != null) return SmokeConfig.PREFER_LIGHTER.get() ? lighter : match;
        return lighter != null ? lighter : match;
    }

    public static void start(ServerPlayer p) {
        ItemStack f = fire(p);
        if (f == null || busy(p)) return;
        S s = new S();
        s.start = p.level().getGameTime();
        int lo = SmokeConfig.PUFFS_MIN.get(), hi = Math.max(lo, SmokeConfig.PUFFS_MAX.get());
        s.puffs = lo + p.getRandom().nextInt(hi - lo + 1);
        s.match = f.is(ModItems.MATCHES.get());
        if (s.match) {                                                                    // 성냥이 줄수록 마찰면이 닳아 잘 안 붙음 → 헛긋기
            double left = (f.getMaxDamage() - f.getDamageValue()) / (double) Math.max(1, f.getMaxDamage());
            double ok = SmokeConfig.MATCH_OK_EMPTY.get() + (SmokeConfig.MATCH_OK_FULL.get() - SmokeConfig.MATCH_OK_EMPTY.get()) * left;
            while (s.extra < SmokeConfig.MATCH_MAX_FAILS.get() && p.getRandom().nextDouble() >= ok) s.extra++;
        }
        s.slot = p.getInventory().selected;
        ACTIVE.put(p.getUUID(), s);
        send(p, s, false);
    }

    private static void send(ServerPlayer p, S s, boolean end) {
        CompoundTag t = new CompoundTag();
        t.putString("k", "smoke");
        t.putInt("id", p.getId());
        if (end) t.putBoolean("end", true);
        else { t.putLong("st", s.start); t.putInt("n", s.puffs); t.putBoolean("m", s.match); t.putInt("x", s.extra); t.putLong("o", s.abort); }
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(p, new MobPayloads.Data(t));
    }

    private static void stop(ServerPlayer p) {
        S s = ACTIVE.remove(p.getUUID());
        if (s != null) send(p, s, true);
    }

    /** 그만 피우기: 불붙기 전이면 그냥 내리고, 붙은 뒤면 곧바로 꽁초를 튕겨 버림 */
    private static void abort(ServerPlayer p, S s, long now) {
        SmokeTimeline tl = SmokeTimeline.get();
        if (tl.intro(s.match).map(now - s.start, s.extra) < tl.intro(s.match).lit) { stop(p); return; }
        if (s.abort >= 0 || now >= tl.outroStart(s.start, s.puffs, s.match, s.extra, -1)) return;
        s.abort = now;
        send(p, s, false);
    }

    private static void sound(ServerPlayer p, String name) {
        var h = ModSounds.SMOKE.get(name);
        if (h == null) return;
        float pitch = 0.92F + p.getRandom().nextFloat() * 0.16F;
        p.level().playSound(null, p.getX(), p.getEyeY() - 0.1, p.getZ(), h.get(), SoundSource.PLAYERS, name.equals("exhale") || name.equals("inhale") ? 0.55F : 0.8F, pitch);
    }
    private static void sounds(ServerPlayer p, List<SmokeTimeline.Ev> ev, long t) {
        for (SmokeTimeline.Ev e : ev) if (e.t() == t) sound(p, e.s());
    }

    @SubscribeEvent
    public static void tick(PlayerTickEvent.Post e) {
        if (!(e.getEntity() instanceof ServerPlayer p)) return;
        S s = ACTIVE.get(p.getUUID());
        if (s == null) return;
        SmokeTimeline tl = SmokeTimeline.get();
        long now = p.level().getGameTime();
        if (!p.isAlive() || p.isSleeping() || p.isSpectator()) { stop(p); return; }
        if (p.getInventory().selected != s.slot && SmokeConfig.SWITCH_ABORTS.get()) abort(p, s, now);
        else if (p.getInventory().selected != s.slot) p.getInventory().selected = s.slot;

        long outro = tl.outroStart(s.start, s.puffs, s.match, s.extra, s.abort);
        SmokeTimeline.Intro in = tl.intro(s.match);
        if (now < outro) {
            long t = now - s.start;
            if (t < in.len(s.extra)) {
                float loop = in.loopLocal(t, s.extra);
                if (loop >= 0) { sounds(p, in.restrikeSounds, (long) loop); return; }        // 헛긋기 (불이 안 붙음)
                long tm = (long) in.map(t, s.extra);
                sounds(p, in.sounds, tm);
                sounds(p, in.firstSounds, tm);
                if (tm == in.packAt && t == tm) {                                             // 입술로 한 개비 뽑음 → 갑 -1
                    ItemStack pack = p.getInventory().getItem(s.slot);
                    if (pack.is(ModItems.CIGARETTE_PACK.get()) && SmokeConfig.PACK_COST.get() > 0)
                        pack.hurtAndBreak(SmokeConfig.PACK_COST.get(), p, EquipmentSlot.MAINHAND);
                }
                if (tm == in.lit && (t == tm || t - tm == (long) s.extra * in.restrikeLen))        // 첫 모금 → 정신력 (요구 #179)
                    com.example.encroach.core.Sanity.add(p, com.example.encroach.SanityConfig.SMOKE_LIT.get());
                if (tm == in.fireAt && (t == tm || t - tm == (long) s.extra * in.restrikeLen)) {   // 불붙음 → 라이터 · 성냥 -1
                    ItemStack f = fire(p);
                    int cost = s.match ? SmokeConfig.MATCH_COST.get() : SmokeConfig.LIGHTER_COST.get();
                    if (f != null && cost > 0) f.hurtAndBreak(cost, (ServerLevel) p.level(), p, it -> {});
                }
            } else {
                long pt = (t - in.len(s.extra)) % tl.puffLen;
                sounds(p, tl.puffSounds, pt);
                if (tl.inhale != null && tl.inhale.length > 1 && pt == tl.inhale[1])                  // 한 모금 들이마심 끝 → 정신력
                    com.example.encroach.core.Sanity.add(p, com.example.encroach.SanityConfig.SMOKE_PUFF.get());
            }
            return;
        }
        long lt = now - outro;
        sounds(p, tl.outroSounds, lt);
        if (lt == tl.release) flick(p);
        if (lt >= tl.outroLen) {
            stop(p);
            int calm = SmokeConfig.CALM_TICKS.get();
            if (calm > 0 && s.abort < 0) p.addEffect(new MobEffectInstance(MobEffects.DIG_SPEED, calm, 0, false, false, true));
            if (s.abort < 0) com.example.encroach.core.Sanity.add(p, com.example.encroach.SanityConfig.SMOKE_FINISH.get());   // 끝까지 피움
        }
    }

    /** 꽁초를 오른쪽 앞으로 튕김 */
    private static void flick(ServerPlayer p) {
        Vec3 look = p.getLookAngle();
        Vec3 right = new Vec3(-look.z, 0, look.x).normalize();
        if (p.getMainArm() == net.minecraft.world.entity.HumanoidArm.LEFT) right = right.scale(-1);
        Vec3 pos = p.getEyePosition().add(look.scale(0.45)).add(right.scale(0.25)).add(0, -0.35, 0);
        double v = SmokeConfig.FLICK_SPEED.get();
        Vec3 vel = look.scale(v).add(right.scale(v * 0.55)).add(0, v * 0.6, 0);
        CigaretteButtEntity b = new CigaretteButtEntity(p.level(), pos, vel);
        p.level().addFreshEntity(b);
    }

    @SubscribeEvent
    public static void hurt(LivingDamageEvent.Post e) {
        if (e.getEntity() instanceof ServerPlayer p && SmokeConfig.HURT_ABORTS.get()) {
            S s = ACTIVE.get(p.getUUID());
            if (s != null) abort(p, s, p.level().getGameTime());
        }
    }
    @SubscribeEvent public static void logout(PlayerEvent.PlayerLoggedOutEvent e) { ACTIVE.remove(e.getEntity().getUUID()); }
    @SubscribeEvent public static void dim(PlayerEvent.PlayerChangedDimensionEvent e) { if (e.getEntity() instanceof ServerPlayer p) stop(p); }
    /** 나중에 시야에 들어온 사람에게도 지금 피우는 중임을 알림 */
    @SubscribeEvent
    public static void track(PlayerEvent.StartTracking e) {
        if (e.getTarget() instanceof ServerPlayer p && e.getEntity() instanceof ServerPlayer viewer) {
            S s = ACTIVE.get(p.getUUID());
            if (s == null) return;
            CompoundTag t = new CompoundTag();
            t.putString("k", "smoke"); t.putInt("id", p.getId());
            t.putLong("st", s.start); t.putInt("n", s.puffs); t.putBoolean("m", s.match); t.putInt("x", s.extra); t.putLong("o", s.abort);
            PacketDistributor.sendToPlayer(viewer, new MobPayloads.Data(t));
        }
    }
}
