package com.example.encroach.entity.npc;

import com.example.encroach.core.EncroachData;
import com.example.encroach.entity.ModEntities;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BarrelBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/**
 * ACR 등장 방식
 *  - 순찰대: 잠식 2단계부터 1분마다 확률로 플레이어 56~80칸 밖에 3~5명 분대가 나타나 들판을 돌아다님
 *  - 보급 공수: 잠식 3단계부터 2분마다 확률로 근처에 붉은 연막 → 5초 뒤 보급 상자(약품·자재)가 떨어지고 4명이 지키러 옴
 *  - 습격: 잠식 4단계부터 드물게 6~8명(저격수·정화병 포함)이 곧장 플레이어를 노리고 포위해 옴
 */
public final class PmcSpawns {
    private static final List<Object[]> DROPS = new ArrayList<>();                 // {ServerLevel, BlockPos, 떨어질 시각}
    public static final ResourceKey<net.minecraft.world.level.storage.loot.LootTable> SUPPLY =
            ResourceKey.create(Registries.LOOT_TABLE, ResourceLocation.fromNamespaceAndPath("encroach", "chests/acr_supply"));

    public static void tick(MinecraftServer server) {
        ServerLevel level = server.overworld();
        long t = server.getTickCount();
        tickDrops(level, t);
        if (t % 1200 != 600) return;
        int phase = EncroachData.get(server).phase();
        if (phase < 2) return;
        for (ServerPlayer p : level.players()) {
            if (p.isSpectator() || p.isCreative()) continue;
            if (!level.getEntitiesOfClass(PmcEntity.class, p.getBoundingBox().inflate(96, 48, 96)).isEmpty()) continue;
            RandomSource r = level.random;
            if (phase >= 4 && r.nextFloat() < 0.06F) { raid(level, p); continue; }
            if (phase >= 3 && t % 2400 == 600 && r.nextFloat() < 0.15F) { airdrop(level, p); continue; }
            if (r.nextFloat() < 0.12F + phase * 0.02F) patrol(level, p);
        }
    }

    static BlockPos surface(ServerLevel l, double x, double z) {
        BlockPos p = BlockPos.containing(x, 0, z);
        if (!l.hasChunkAt(p)) return null;
        int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, p.getX(), p.getZ());
        BlockPos at = new BlockPos(p.getX(), y, p.getZ());
        if (!l.getBlockState(at.below()).getFluidState().isEmpty()) return null;
        return at;
    }

    private static BlockPos around(ServerLevel l, ServerPlayer p, double min, double max) {
        for (int i = 0; i < 10; i++) {
            double a = l.random.nextDouble() * Math.PI * 2, d = min + l.random.nextDouble() * (max - min);
            BlockPos b = surface(l, p.getX() + Math.cos(a) * d, p.getZ() + Math.sin(a) * d);
            if (b != null) return b;
        }
        return null;
    }

    /** 분대 구성: 첫 대원은 소총수(지휘), 나머지는 섞어서 */
    public static List<PmcEntity> spawnSquad(ServerLevelAccessor l, BlockPos at, int n, boolean sniper, boolean purifier, RandomSource r) {
        List<EntityType<PmcEntity>> kinds = new ArrayList<>();
        kinds.add(ModEntities.ACR_RIFLEMAN.get());
        if (sniper) kinds.add(ModEntities.ACR_SNIPER.get());
        if (purifier) kinds.add(ModEntities.ACR_PURIFIER.get());
        while (kinds.size() < n) kinds.add(r.nextFloat() < 0.55F ? ModEntities.ACR_RIFLEMAN.get() : ModEntities.ACR_SHOTGUNNER.get());
        List<PmcEntity> out = new ArrayList<>();
        int theme = r.nextInt(PmcLoadout.SETS.length);                 // 분대 하나는 같은 위장 계열
        for (int i = 0; i < kinds.size(); i++) {
            PmcEntity e = kinds.get(i).create(l.getLevel());
            if (e == null) continue;
            e.theme = theme;
            BlockPos s = at.offset(r.nextInt(5) - 2, 0, r.nextInt(5) - 2);
            int y = l.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, s.getX(), s.getZ());
            e.moveTo(s.getX() + 0.5, y, s.getZ() + 0.5, r.nextFloat() * 360, 0);
            e.finalizeSpawn(l, l.getCurrentDifficultyAt(s), MobSpawnType.EVENT, null);
            out.add(e);
        }
        return out;
    }

    private static void patrol(ServerLevel l, ServerPlayer p) {
        BlockPos at = around(l, p, 56, 80);
        if (at == null) return;
        int phase = EncroachData.get(l.getServer()).phase();
        List<PmcEntity> sq = spawnSquad(l, at, 3 + l.random.nextInt(3), l.random.nextFloat() < 0.3F, phase >= 3 && l.random.nextFloat() < 0.3F, l.random);
        for (PmcEntity e : sq) l.addFreshEntity(e);
        PmcSquad.form(sq, null);
    }

    private static void raid(ServerLevel l, ServerPlayer p) {
        BlockPos at = around(l, p, 38, 48);
        if (at == null) return;
        List<PmcEntity> sq = spawnSquad(l, at, 6 + l.random.nextInt(3), true, true, l.random);
        for (PmcEntity e : sq) l.addFreshEntity(e);
        PmcSquad s = PmcSquad.form(sq, null);
        s.focus = p; s.engagedAt = l.getGameTime(); s.lastSeen = s.engagedAt;
        p.sendSystemMessage(Component.translatable("message.encroach.acr_raid").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
        l.playSound(null, p.blockPosition(), SoundEvents.RAID_HORN.value(), SoundSource.HOSTILE, 0.6F, 1.4F);
    }

    private static void airdrop(ServerLevel l, ServerPlayer p) {
        BlockPos at = around(l, p, 28, 48);
        if (at == null) return;
        DROPS.add(new Object[]{l, at, l.getGameTime() + 100});
        p.sendSystemMessage(Component.translatable("message.encroach.acr_airdrop").withStyle(ChatFormatting.DARK_AQUA, ChatFormatting.ITALIC));
    }

    private static void tickDrops(ServerLevel l, long t) {
        for (Iterator<Object[]> it = DROPS.iterator(); it.hasNext(); ) {
            Object[] d = it.next();
            ServerLevel sl = (ServerLevel) d[0]; BlockPos at = (BlockPos) d[1]; long when = (long) d[2];
            long now = sl.getGameTime();
            if (now % 4 == 0) {                                                      // 붉은 연막 기둥
                sl.sendParticles(ParticleTypes.CAMPFIRE_SIGNAL_SMOKE, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 3, 0.2, 0.1, 0.2, 0.02);
                sl.sendParticles(new net.minecraft.core.particles.DustParticleOptions(new org.joml.Vector3f(1.0F, 0.1F, 0.1F), 2.0F), at.getX() + 0.5, at.getY() + 1.5, at.getZ() + 0.5, 6, 0.4, 1.0, 0.4, 0.0);
            }
            if (now < when) continue;
            it.remove();
            sl.setBlockAndUpdate(at, com.example.encroach.block.prop.Props.SUPPLY_CRATE.get().defaultBlockState());   // 보급 상자 (바닐라 통 대신)
            net.minecraft.world.RandomizableContainer.setBlockEntityLootTable(sl, sl.random, at, SUPPLY);
            sl.playSound(null, at, SoundEvents.ANVIL_LAND, SoundSource.BLOCKS, 1.0F, 0.6F);
            sl.sendParticles(ParticleTypes.EXPLOSION, at.getX() + 0.5, at.getY() + 0.5, at.getZ() + 0.5, 1, 0, 0, 0, 0);
            List<PmcEntity> sq = spawnSquad(sl, at.offset(6, 0, 6), 4, false, sl.random.nextBoolean(), sl.random);
            for (PmcEntity e : sq) { e.setHome(at); sl.addFreshEntity(e); }
            PmcSquad.form(sq, at);
        }
    }

    private PmcSpawns() {}
}
