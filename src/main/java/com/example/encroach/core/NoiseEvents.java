package com.example.encroach.core;

import com.example.encroach.EncroachConfig;
import com.example.encroach.entity.infected.ai.InvestigateNoiseGoal;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;

/**
 * 소리(총소리 등)를 듣고 그 자리로 몰려오는 기능.
 * 소리를 낸 위치를 몹의 저장 데이터에 적어 두면, {@link InvestigateNoiseGoal} 이 그곳으로 걸어간다.
 * TaCZ 연동은 {@link #emit} 만 부르면 되므로 다른 소리(폭발 등)도 나중에 같은 방식으로 붙일 수 있다.
 */
public final class NoiseEvents {
    public static final String KEY_POS = "encroach_noise_pos";
    public static final String KEY_UNTIL = "encroach_noise_until";

    public static void init() {
        NeoForge.EVENT_BUS.addListener(NoiseEvents::onJoin);
    }

    /** 몹이 월드에 들어올 때, 소리를 듣는 몹이면 '소리 찾아가기' 행동을 붙인다. */
    private static void onJoin(EntityJoinLevelEvent e) {
        if (e.getLevel().isClientSide) return;
        if (e.getEntity() instanceof PathfinderMob mob && mob.getType().is(ModTags.HEARS_GUNFIRE)) {
            mob.goalSelector.addGoal(4, new InvestigateNoiseGoal(mob));
        }
    }

    /** 소리 종류 (2-4 B 청각): 총성은 hears_gunfire 몹만, 나머지는 모든 감염체가 들음 */
    public enum Kind { GUNFIRE, EXPLOSION, BLOCK_BREAK, DOOR, STEP, BARK, SCREAM, OTHER }

    /** pos 에서 소리가 났다고 알린다. radius 안에서 소리를 듣는 몹 중, 지금 싸우는 상대가 없는 몹이 몰려온다. */
    public static void emit(ServerLevel level, Vec3 pos, double radius) { emit(level, pos, radius, Kind.OTHER, null); }

    public static void emit(ServerLevel level, Vec3 pos, double radius, Kind kind, net.minecraft.world.entity.Entity source) {
        if (radius <= 0) return;
        boolean ai = com.example.encroach.AiConfig.ENABLED.get();
        long until = level.getGameTime() + EncroachConfig.NOISE_MEMORY_TICKS.get();
        BlockPos target = BlockPos.containing(pos);
        double maxR = ai ? radius * com.example.encroach.ai.EncroachAi.maxHearingMul(level) : radius;
        AABB box = new AABB(pos, pos).inflate(maxR);
        for (PathfinderMob mob : level.getEntitiesOfClass(PathfinderMob.class, box, m -> m.isAlive() && m != source)) {
            boolean listener = kind == Kind.GUNFIRE || !ai ? mob.getType().is(ModTags.HEARS_GUNFIRE) : mob.getType().is(ModTags.INFECTED);
            if (!listener) continue;
            if (ai) { if (!com.example.encroach.ai.EncroachAi.hears(mob, pos, radius, kind, source)) continue; }
            else if (mob.distanceToSqr(pos) > radius * radius) continue;
            CompoundTag d = mob.getPersistentData();
            d.putLong(KEY_POS, target.asLong());
            d.putLong(KEY_UNTIL, until);
        }
        com.example.encroach.entity.npc.NpcMind.hearAll(level, pos, radius, kind, source);   // 사람 NPC 도 들음 (12/11)
        // 비명자: 64칸 안의 총소리에 비명으로 반격
        if (kind == Kind.GUNFIRE || kind == Kind.OTHER)
            for (com.example.encroach.entity.infected.ScreamerEntity s : level.getEntitiesOfClass(com.example.encroach.entity.infected.ScreamerEntity.class,
                    new AABB(pos, pos).inflate(64.0), e -> e.isAlive() && e.distanceToSqr(pos) <= 64.0 * 64.0)) {
                s.hearGunfire(pos);
            }
    }

    private NoiseEvents() {}
}
