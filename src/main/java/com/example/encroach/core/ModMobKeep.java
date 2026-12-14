package com.example.encroach.core;

import com.example.encroach.EncroachConfig;
import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Mob;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.MobDespawnEvent;

/**
 * 잠식 몹이 멀어지면 사라지던 문제 (요구 #275).
 *  바닐라 Mob.checkDespawn: 플레이어가 128칸 밖이면 바로 지우고, 32칸 밖이면 매 틱 1/800 확률로 지움
 *  → 감염체 · NPC 가 플레이어가 자리를 비운 사이 사라졌음. 청크가 내려가면 몹은 원래 저장되므로
 *  디스폰만 막으면 돌아왔을 때 그 자리에 그대로 있음.
 *  - 잠식(encroach:) 몹만. 바닐라 · 다른 모드 몹은 그대로.
 *  - 평화로움 난이도에서 사라져야 하는 몹(감염체 · ACR 대원)은 그대로 사라짐.
 *  - 몹 자신이 일부러 떠나며 지우는 것(로펜이 날아가 버림 · 합체 · 숙주 탈취 등)은 디스폰이 아니라 그대로.
 *  - 설정 encroach-common.toml [mobs] keepModMobs 로 끌 수 있음.
 */
public final class ModMobKeep {
    private ModMobKeep() {}

    public static void init() { NeoForge.EVENT_BUS.addListener(EventPriority.HIGH, ModMobKeep::despawn); }

    static void despawn(MobDespawnEvent e) {
        if (!EncroachConfig.KEEP_MOD_MOBS.get()) return;
        Mob m = e.getEntity();
        if (!EncroachMod.MOD_ID.equals(BuiltInRegistries.ENTITY_TYPE.getKey(m.getType()).getNamespace())) return;
        if (m.level().getDifficulty() == Difficulty.PEACEFUL) return;                                // 평화로움: 원래대로 (사라질 몹은 바닐라가 지움)
        e.setResult(MobDespawnEvent.Result.DENY);
    }
}
