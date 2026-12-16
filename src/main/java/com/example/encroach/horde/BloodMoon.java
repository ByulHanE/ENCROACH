package com.example.encroach.horde;

import com.example.encroach.ai.EncroachAi;
import com.example.encroach.core.RedMoon;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Mob;
import net.neoforged.neoforge.network.PacketDistributor;

/** 블러드 문 이벤트 (2단계): 밤마다 낮은 확률 → 붉은 밤 + 대규모 호드 + 감염체 강화 + 상시 스폰 증가. */
public final class BloodMoon {
    private BloodMoon() {}

    static final int NIGHT_START = 13000;   // 밤 시작(판정 시점)

    /** HordeMod 서버틱에서 호출(8틱마다). */
    public static void tick(ServerLevel l, long now, long tod) {
        if (!HordeConfig.ENABLED.get() || !HordeConfig.BM_ENABLED.get()) return;
        BloodMoonData d = BloodMoonData.get(l.getServer());
        if (d.active) {
            if (now >= d.endTime) { end(l, d); return; }
            if (now >= d.nextBuff) { buff(l); d.nextBuff = now + 40; }
            if (now >= d.nextTrickle) { trickle(l); d.nextTrickle = now + HordeConfig.BM_TRICKLE.get(); }
            return;
        }
        // 밤이 시작될 때 하루 한 번 확률 판정
        long day = l.getDayTime() / 24000L;
        if (tod >= NIGHT_START && d.lastRollDay != day) {
            d.lastRollDay = day;
            d.setDirty();
            if (l.random.nextInt(10000) < HordeConfig.BM_CHANCE10K.get()) start(l, d, now, tod);
        }
    }

    private static void start(ServerLevel l, BloodMoonData d, long now, long tod) {
        long dawn = HordeConfig.DAWN_TIME.get();
        long ticksToDawn = tod < dawn ? dawn - tod : 24000L - tod + dawn;
        d.active = true;
        d.endTime = now + ticksToDawn;
        d.nextBuff = now;
        d.nextTrickle = now + HordeConfig.BM_TRICKLE.get();
        d.setDirty();
        RedMoon.set(true);
        sync(l, true);
        // 대규모 호드 (한 단계 위 규모로)
        HordeData hd = HordeData.get(l.getServer());
        if (!hd.active) HordeManager.start(l, hd, HordeData.KIND_BLOODMOON, Math.min(8, EncroachAi.stage() + 1), now, tod);
    }

    private static void end(ServerLevel l, BloodMoonData d) {
        d.active = false;
        d.setDirty();
        RedMoon.set(false);
        sync(l, false);
    }

    /** 블러드 문 중 플레이어 근처 감염체에 이동속도 강화를 거듭 적용(효과는 자연히 만료). */
    private static void buff(ServerLevel l) {
        int rad = Math.max(HordeConfig.SPAWN_MAX.get() + 8, 24);
        int amp = Math.max(0, HordeConfig.BM_SPEED_AMP.get());
        for (ServerPlayer p : l.getServer().getPlayerList().getPlayers()) {
            if (p.level() != l) continue;
            for (Mob m : l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(rad), x -> EncroachAi.peek(x) != null))
                m.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 60, amp, false, false, false));
        }
    }

    /** 블러드 문 중 상시 소규모 스폰(일반 스폰 증가 연출). */
    private static void trickle(ServerLevel l) {
        int stage = EncroachAi.stage();
        int cap = HordeConfig.CAP_PER_PLAYER.get();
        int max = Math.max(HordeConfig.SPAWN_MAX.get(), HordeConfig.SPAWN_MIN.get() + 1);
        int n = Math.max(1, (HordeConfig.MOB_BASE.get() + stage) / 3);
        for (ServerPlayer p : l.getServer().getPlayerList().getPlayers()) {
            if (p.level() != l || p.isSpectator() || p.isCreative()) continue;
            int near = l.getEntitiesOfClass(Mob.class, p.getBoundingBox().inflate(max + 8)).size();
            if (near >= cap) continue;
            HordeManager.spawnAround(l, p, stage, Math.min(n, cap - near));
        }
    }

    public static void sync(ServerLevel l, boolean on) {
        for (ServerPlayer p : l.getServer().getPlayerList().getPlayers())
            PacketDistributor.sendToPlayer(p, new HordePayloads.BloodMoon(on));
    }

    public static void syncTo(ServerPlayer p) {
        boolean on = p.level() instanceof ServerLevel sl && BloodMoonData.get(sl.getServer()).active;
        PacketDistributor.sendToPlayer(p, new HordePayloads.BloodMoon(on));
    }

    /** 서버 시작 시 저장된 상태를 RedMoon 플래그에 복원. */
    public static void restore(ServerLevel l) {
        if (BloodMoonData.get(l.getServer()).active) RedMoon.set(true);
    }
}
