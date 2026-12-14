package com.example.encroach.core;

import com.example.encroach.block.Infestation;
import com.example.encroach.block.ModBlocks;
import com.example.encroach.entity.ModEntities;
import com.example.encroach.entity.infected.ColonyMotherEntity;
import com.example.encroach.sound.ModSounds;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;

/**
 * 잠식 단계가 높아지면 플레이어 주변 어딘가(40~70칸)에 '둥지'가 생기고, 그 한가운데 군체의 어머니가 자리 잡는다.
 *  - 잠식 MIN_PHASE 단계 이상, 1분마다 플레이어마다 확률 CHANCE(단계가 오를수록 조금씩 높아짐)
 *  - 그 플레이어 160칸 안에 이미 어머니가 있으면 생기지 않음, 월드(오버월드)에 동시에 최대 MAX_LOADED 마리
 *  - 둥지: 반경 9칸 땅이 감염 지대로 바뀌고 감염 식물·혹·고름 웅덩이, 알 몇 개가 미리 놓임
 */
public final class NestSpawner {
    public static final int MIN_PHASE = 5;
    private static final int INTERVAL = 1200, MAX_LOADED = 3, NEST_RADIUS = 9;
    private static final float CHANCE = 0.10F;

    public static void tick(MinecraftServer server) {
        if (server.getTickCount() % INTERVAL != 0) return;
        ServerLevel level = server.overworld();
        int phase = EncroachData.get(server).phase();
        if (phase < MIN_PHASE) return;
        int loaded = level.getEntities(ModEntities.COLONY_MOTHER.get(), e -> e.isAlive()).size();
        for (ServerPlayer p : level.players()) {
            if (loaded >= MAX_LOADED) return;
            if (p.isSpectator()) continue;
            if (level.random.nextFloat() >= CHANCE * (1.0F + (phase - MIN_PHASE) * 0.5F)) continue;
            if (!level.getEntitiesOfClass(ColonyMotherEntity.class, p.getBoundingBox().inflate(160.0, 96.0, 160.0)).isEmpty()) continue;
            if (tryNest(level, p, level.random)) loaded++;
        }
    }

    private static boolean tryNest(ServerLevel level, ServerPlayer p, RandomSource rnd) {
        for (int attempt = 0; attempt < 8; attempt++) {
            double a = rnd.nextDouble() * Math.PI * 2, d = 40 + rnd.nextDouble() * 30;
            int x = (int) (p.getX() + Math.cos(a) * d), z = (int) (p.getZ() + Math.sin(a) * d);
            if (!level.hasChunkAt(new BlockPos(x, 0, z))) continue;
            BlockPos center = surface(level, x, z);
            if (center == null) continue;
            // 너무 울퉁불퉁하면 다른 곳
            boolean flat = true;
            for (int k = 0; k < 4 && flat; k++) {
                BlockPos q = surface(level, x + (k < 2 ? (k == 0 ? 4 : -4) : 0), z + (k >= 2 ? (k == 2 ? 4 : -4) : 0));
                if (q == null || Math.abs(q.getY() - center.getY()) > 3) flat = false;
            }
            if (!flat) continue;
            buildNest(level, center, rnd);
            ColonyMotherEntity m = ModEntities.COLONY_MOTHER.get().create(level);
            if (m == null) return false;
            m.moveTo(center.getX() + 0.5, center.getY(), center.getZ() + 0.5, rnd.nextFloat() * 360.0F, 0.0F);
            m.finalizeSpawn(level, level.getCurrentDifficultyAt(center), MobSpawnType.EVENT, null);
            m.setPersistenceRequired();
            level.addFreshEntity(m);
            p.sendSystemMessage(Component.translatable("message.encroach.nest_formed").withStyle(ChatFormatting.DARK_RED, ChatFormatting.ITALIC));
            level.playSound(null, p.blockPosition(), ModSounds.MOTHER_CALL.get(), SoundSource.HOSTILE, 0.6F, 0.6F);
            return true;
        }
        return false;
    }

    /** (x,z) 기둥에서 서 있을 수 있는 땅 바로 위 칸. 물·용암 위면 null */
    private static BlockPos surface(ServerLevel level, int x, int z) {
        int y = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        BlockPos at = new BlockPos(x, y, z);
        BlockState below = level.getBlockState(at.below());
        if (!below.getFluidState().isEmpty() || !below.isSolid()) return null;
        return at;
    }

    private static void buildNest(ServerLevel level, BlockPos center, RandomSource rnd) {
        for (int dx = -NEST_RADIUS; dx <= NEST_RADIUS; dx++) {
            for (int dz = -NEST_RADIUS; dz <= NEST_RADIUS; dz++) {
                double r = Math.sqrt(dx * dx + dz * dz);
                if (r > NEST_RADIUS + rnd.nextDouble() * 1.5 - 0.75) continue;
                BlockPos top = surface(level, center.getX() + dx, center.getZ() + dz);
                if (top == null) continue;
                Infestation.tryConvert(level, top.below(), rnd);
                if (r > 3.5 && rnd.nextInt(7) == 0) Infestation.decorate(level, top, rnd);
            }
        }
        for (int i = 0; i < 5; i++) {                                            // 미리 낳아 둔 알
            double a = rnd.nextDouble() * Math.PI * 2, r = 4 + rnd.nextDouble() * 4;
            BlockPos top = surface(level, center.getX() + (int) (Math.cos(a) * r), center.getZ() + (int) (Math.sin(a) * r));
            if (top == null) continue;
            BlockState egg = ModBlocks.INFESTED_EGG.get().defaultBlockState();
            if (level.getBlockState(top).isAir() && egg.canSurvive(level, top)) level.setBlockAndUpdate(top, egg);
        }
    }

    private NestSpawner() {}
}
