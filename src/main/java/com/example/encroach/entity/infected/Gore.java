package com.example.encroach.entity.infected;

import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

/** 피 튀기기 · 살점 터지기 연출 (서버에서 파티클을 뿌리면 모든 플레이어에게 보임) */
public final class Gore {
    private Gore() {}

    private static final BlockParticleOption BLOOD = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.REDSTONE_BLOCK.defaultBlockState());
    private static final BlockParticleOption DARK_BLOOD = new BlockParticleOption(ParticleTypes.BLOCK, Blocks.NETHER_WART_BLOCK.defaultBlockState());
    private static final ItemParticleOption FLESH = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.ROTTEN_FLESH));
    private static final ItemParticleOption BONE = new ItemParticleOption(ParticleTypes.ITEM, new ItemStack(Items.BONE));

    /** 맞았을 때: 피해량에 비례해 피가 튐 */
    public static void bleed(ServerLevel level, Entity e, float amount) {
        int n = (int) Math.min(40, 8 + amount * 4);
        double w = e.getBbWidth() * 0.3, h = e.getBbHeight() * 0.25;
        level.sendParticles(BLOOD, e.getX(), e.getY(0.6), e.getZ(), n, w, h, w, 0.2);
        level.sendParticles(DARK_BLOOD, e.getX(), e.getY(0.5), e.getZ(), n / 2, w, h, w, 0.15);
    }

    /** 죽었을 때: 피·살점·뼈 조각이 터져 나옴 */
    public static void burst(ServerLevel level, Entity e) {
        double w = e.getBbWidth() * 0.4, h = e.getBbHeight() * 0.3;
        level.sendParticles(BLOOD, e.getX(), e.getY(0.5), e.getZ(), 90, w, h, w, 0.35);
        level.sendParticles(DARK_BLOOD, e.getX(), e.getY(0.5), e.getZ(), 50, w, h, w, 0.3);
        level.sendParticles(FLESH, e.getX(), e.getY(0.5), e.getZ(), 18, w, h, w, 0.25);
        level.sendParticles(BONE, e.getX(), e.getY(0.5), e.getZ(), 10, w, h, w, 0.25);
        level.playSound(null, e.blockPosition(), SoundEvents.SLIME_SQUISH, SoundSource.HOSTILE, 1.2f, 0.5f);
    }
}
