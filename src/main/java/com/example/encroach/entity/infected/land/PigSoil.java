package com.example.encroach.entity.infected.land;

import com.example.encroach.PigConfig;
import com.example.encroach.core.EncroachData;
import com.example.encroach.entity.infected.InfectedHumanEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

import java.util.*;

/**
 * 감염 흙 (토르크 트리아스 돌진 · 파헤치기 자국): 풀 · 흙 블록이 뿌리 박힌 흙으로 바뀌어 붉은 포자가 피어오름.
 * 위를 밟는 생물(감염체 제외) 이동 −15% · 위 작물이 썩어 사라짐. PigConfig.SOIL 초 뒤 원래 블록으로 (잠식 3단계부터는 계속 남음).
 */
public final class PigSoil {
    private PigSoil() {}
    private record Spot(BlockState orig, long until) {}
    private static final Map<ServerLevel, Map<BlockPos, Spot>> AT = new WeakHashMap<>();
    private static final int MAX = 768;

    /** 발밑 블록을 감염 흙으로 */
    public static void mark(ServerLevel sl, BlockPos feet) {
        BlockPos p = feet.below();
        BlockState s = sl.getBlockState(p);
        if (!(s.is(Blocks.GRASS_BLOCK) || s.is(Blocks.DIRT) || s.is(Blocks.COARSE_DIRT) || s.is(Blocks.PODZOL) || s.is(Blocks.MYCELIUM) || s.is(Blocks.FARMLAND))) return;
        var m = AT.computeIfAbsent(sl, k -> new HashMap<>());
        if (m.size() >= MAX) return;
        boolean keep = EncroachData.get(sl.getServer()).phase() >= 3;
        long until = keep ? Long.MAX_VALUE : sl.getGameTime() + PigConfig.SOIL.get() * 20L;
        m.put(p.immutable(), new Spot(s.is(Blocks.FARMLAND) ? Blocks.DIRT.defaultBlockState() : s, until));
        sl.setBlockAndUpdate(p, Blocks.ROOTED_DIRT.defaultBlockState());
        rot(sl, p.above());
        sl.sendParticles(ParticleTypes.CRIMSON_SPORE, p.getX() + 0.5, p.getY() + 1.05, p.getZ() + 0.5, 4, 0.3, 0.05, 0.3, 0);
    }
    private static void rot(ServerLevel sl, BlockPos up) {
        BlockState c = sl.getBlockState(up);
        if (c.getBlock() instanceof CropBlock || c.is(BlockTags.CROPS)) {
            sl.destroyBlock(up, false);
            sl.sendParticles(ParticleTypes.ASH, up.getX() + 0.5, up.getY() + 0.3, up.getZ() + 0.5, 8, 0.25, 0.2, 0.25, 0);
        }
    }

    public static void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post e) {
        if (AT.isEmpty()) return;
        for (var lv : AT.entrySet()) {
            ServerLevel sl = lv.getKey();
            long now = sl.getGameTime();
            if (now % 10 != 0) continue;
            Iterator<Map.Entry<BlockPos, Spot>> it = lv.getValue().entrySet().iterator();
            while (it.hasNext()) {
                var en = it.next(); BlockPos p = en.getKey();
                if (!sl.isLoaded(p)) continue;
                if (!sl.getBlockState(p).is(Blocks.ROOTED_DIRT)) { it.remove(); continue; }
                if (en.getValue().until <= now) { sl.setBlockAndUpdate(p, en.getValue().orig); it.remove(); continue; }
                for (LivingEntity le : sl.getEntitiesOfClass(LivingEntity.class, new AABB(p.above()).inflate(0, -0.4, 0), x -> x.onGround() && !InfectedHumanEntity.isInfected(x)))
                    le.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 15, 0, false, false));
                if (now % 40 == 0) { rot(sl, p.above()); if (sl.random.nextInt(4) == 0) sl.sendParticles(ParticleTypes.CRIMSON_SPORE, p.getX() + 0.5, p.getY() + 1.05, p.getZ() + 0.5, 1, 0.3, 0.02, 0.3, 0); }
            }
        }
    }
}
