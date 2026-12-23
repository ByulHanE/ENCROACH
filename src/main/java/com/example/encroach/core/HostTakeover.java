package com.example.encroach.core;

import com.example.encroach.EncroachConfig;
import com.example.encroach.effect.ModEffects;
import com.example.encroach.entity.ModEntities;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.tick.EntityTickEvent;

/**
 * 머리 기생체가 파고든 숙주. 바로 변하지 않음:
 *  - 잠복 시간(설정값, 기본 5분 + 무작위 최대 2분)이 지나면 감염 인간으로 변함
 *  - 그 전에 죽으면 그 자리에서 감염 인간으로 되살아남 (균사 침투가 최대 단계라서 EncroachEvents 가 처리)
 *  - 잠복 중에는 평소처럼 지내지만, 가끔 몸을 움찔하고 끝이 가까울수록 자주 경련함
 * 해독제를 먹이면(주민에게는 아직 방법 없음) 막을 수 있게 나중에 확장 가능.
 */
public final class HostTakeover {
    private static final String KEY = "encroach_takeover_at";
    private static final String START = "encroach_takeover_start";
    private static final String INTO = "encroach_takeover_into";

    public static void init() {
        NeoForge.EVENT_BUS.addListener(HostTakeover::onTick);
    }

    public static boolean isTaken(LivingEntity e) {
        return e.getPersistentData().contains(KEY);
    }

    public static void begin(ServerLevel level, LivingEntity host) {
        begin(level, host, ModEntities.INFECTED_HUMAN.get());
    }

    /** 잠복이 끝나거나 숙주가 죽었을 때 무엇으로 변하는지 (기생체 종류마다 다름). 기록이 없으면 null */
    public static EntityType<? extends Mob> into(LivingEntity host) {
        if (!host.getPersistentData().contains(INTO)) return null;
        EntityType<?> t = BuiltInRegistries.ENTITY_TYPE.get(ResourceLocation.parse(host.getPersistentData().getString(INTO)));
        @SuppressWarnings("unchecked") EntityType<? extends Mob> m = (EntityType<? extends Mob>) t;
        return m;
    }

    public static void begin(ServerLevel level, LivingEntity host, EntityType<? extends Mob> into) {
        host.getPersistentData().putString(INTO, BuiltInRegistries.ENTITY_TYPE.getKey(into).toString());
        int delay = EncroachConfig.TAKEOVER_TICKS.get() + level.random.nextInt(EncroachConfig.TAKEOVER_RANDOM.get() + 1);
        long now = level.getGameTime();
        host.getPersistentData().putLong(START, now);
        host.getPersistentData().putLong(KEY, now + delay);
        // 균사 침투 최대 단계: 잠복 중에 죽으면 바로 감염체로 되살아남
        host.addEffect(new MobEffectInstance(ModEffects.MYCELIUM, delay + 200, EncroachConfig.INFECTION_MAX_LEVEL.get(), false, true, true));
        host.addEffect(new MobEffectInstance(MobEffects.CONFUSION, 60, 0, false, false));    // 파고드는 순간만 휘청
        if (host instanceof Mob m) m.getNavigation().stop();
    }

    private static void onTick(EntityTickEvent.Post e) {
        if (!(e.getEntity() instanceof LivingEntity host) || !(host.level() instanceof ServerLevel level)) return;
        if (!host.getPersistentData().contains(KEY) || !host.isAlive()) return;
        long now = level.getGameTime(), at = host.getPersistentData().getLong(KEY), start = host.getPersistentData().getLong(START);
        float progress = at > start ? (now - start) / (float) (at - start) : 1.0F;   // 0 → 1

        // 잠복 증상: 끝이 가까울수록 자주 움찔(처음엔 약 30초에 한 번, 끝무렵엔 몇 초에 한 번)
        int every = Math.max(40, (int) (600 * (1.0F - progress)));
        if (now % every == 0) {
            host.setYRot(host.getYRot() + (level.random.nextFloat() - 0.5F) * 60F);
            host.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 3, false, false));
            level.playSound(null, host.blockPosition(), SoundEvents.SLIME_SQUISH_SMALL, SoundSource.HOSTILE, 0.6F, 0.5F);
        }
        if (now < at) return;

        EntityType<? extends Mob> type = into(host);
        Mob mob = (type != null ? type : ModEntities.INFECTED_HUMAN.get()).create(level);
        if (mob == null) return;
        mob.moveTo(host.getX(), host.getY(), host.getZ(), host.getYRot(), host.getXRot());
        mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.CONVERSION, null);
        if (host.hasCustomName()) mob.setCustomName(host.getCustomName());
        if (host instanceof com.example.encroach.entity.npc.PmcEntity && !host.getMainHandItem().isEmpty()) {   // Q-018: '총을 든 감염 인간' — 총은 겉모습만 (쏘지 못하고 휘두름), 죽어도 안 떨굼
            mob.setItemSlot(net.minecraft.world.entity.EquipmentSlot.MAINHAND, host.getMainHandItem().copy());
            mob.setDropChance(net.minecraft.world.entity.EquipmentSlot.MAINHAND, 0.0F);
        }
        level.addFreshEntity(mob);
        level.playSound(null, host.blockPosition(), SoundEvents.ZOMBIE_VILLAGER_CONVERTED, SoundSource.HOSTILE, 1.0F, 0.5F);
        host.discard();
        EncroachData.get(level.getServer()).addPoints(level.getServer(), EncroachConfig.POINTS_INFECT.get());
    }

    private HostTakeover() {}
}
