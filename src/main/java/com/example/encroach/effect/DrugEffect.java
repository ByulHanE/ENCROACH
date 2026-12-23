package com.example.encroach.effect;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

/**
 * 인젝터(마약성 약물)에서 오는 이 모드만의 효과. 대부분은 속성 수정자(ModEffects 에서 붙임)이고,
 * 몇 가지는 틱마다 따로 동작함:
 *  - 금단 증상: 2초마다 허기 소모
 *  - 부정맥: 3초마다 심장 박동음, 달리고 있으면(또는 II 단계면 가끔) 가슴이 조여 피해 1 + 잠깐 구속
 *  - 환각: 그 플레이어에게만 들리는 가짜 소리 (감염체 웅얼거림, 발소리, 크리퍼 쉭 …)
 *  - 시야 협착: 클라이언트에서 시야각을 좁히고 가장자리를 어둡게 (client.DrugOverlay)
 */
public class DrugEffect extends MobEffect {
    public enum Kind { PLAIN, WITHDRAWAL, ARRHYTHMIA, HALLUCINATION }
    private final Kind kind;

    public DrugEffect(MobEffectCategory cat, int color, Kind kind) { super(cat, color); this.kind = kind; }
    public DrugEffect(MobEffectCategory cat, int color) { this(cat, color, Kind.PLAIN); }

    @Override
    public boolean shouldApplyEffectTickThisTick(int duration, int amp) {
        return switch (kind) {
            case WITHDRAWAL -> duration % 40 == 0;
            case ARRHYTHMIA -> duration % 60 == 0;
            case HALLUCINATION -> duration % 20 == 0;
            default -> false;
        };
    }

    @Override
    public boolean applyEffectTick(LivingEntity e, int amp) {
        if (e.level().isClientSide) return true;
        switch (kind) {
            case WITHDRAWAL -> { if (e instanceof Player p) p.causeFoodExhaustion(1.5F * (amp + 1)); }
            case ARRHYTHMIA -> {
                if (e instanceof ServerPlayer sp) hear(sp, SoundEvents.WARDEN_HEARTBEAT, sp.getX(), sp.getY(), sp.getZ(), 0.9F, 0.8F + e.getRandom().nextFloat() * 0.5F);
                if (e.isSprinting() || amp > 0 && e.getRandom().nextFloat() < 0.35F) {
                    e.hurt(e.damageSources().magic(), 1.0F);
                    e.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 30, 1, false, false));
                    e.setSprinting(false);
                }
            }
            case HALLUCINATION -> {
                if (!(e instanceof ServerPlayer sp) || e.getRandom().nextInt(amp > 0 ? 3 : 5) != 0) return true;
                SoundEvent[] pool = {SoundEvents.ZOMBIE_AMBIENT, SoundEvents.CREEPER_PRIMED, SoundEvents.SPIDER_AMBIENT, SoundEvents.STONE_STEP,
                        SoundEvents.ZOMBIE_VILLAGER_AMBIENT, SoundEvents.SCULK_SHRIEKER_SHRIEK, SoundEvents.ENDERMAN_STARE, SoundEvents.GRAVEL_STEP,
                        SoundEvents.WOODEN_DOOR_OPEN, SoundEvents.PLAYER_HURT, SoundEvents.SKELETON_STEP, SoundEvents.AMBIENT_CAVE.value()};
                SoundEvent s = pool[e.getRandom().nextInt(pool.length)];
                float a = e.getRandom().nextFloat() * Mth.TWO_PI, r = 4 + e.getRandom().nextFloat() * 8;
                hear(sp, s, sp.getX() + Mth.cos(a) * r, sp.getY() + e.getRandom().nextFloat() * 2 - 0.5, sp.getZ() + Mth.sin(a) * r,
                        0.6F + e.getRandom().nextFloat() * 0.4F, 0.7F + e.getRandom().nextFloat() * 0.5F);
            }
            default -> {}
        }
        return true;
    }

    /** 이 플레이어에게만 들리는 소리 */
    private static void hear(ServerPlayer p, SoundEvent s, double x, double y, double z, float vol, float pitch) {
        Holder<SoundEvent> h = BuiltInRegistries.SOUND_EVENT.wrapAsHolder(s);
        p.connection.send(new ClientboundSoundPacket(h, SoundSource.HOSTILE, x, y, z, vol, pitch, p.getRandom().nextLong()));
    }
}
