package com.example.encroach.horde;

import com.example.encroach.entity.ModEntities;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.ArrayList;
import java.util.List;

/**
 * 잠식 단계(0~8)에 맞춰 호드 웨이브의 감염체 구성을 뽑는다.
 * 합의된 표:
 *   0~1  감염 인간 · 가축(소·양·돼지) · 감염 늑대
 *   2~3  + 감염 주민 · 감염 거미 · 감염 말
 *   4~5  + 군인 좀비 · 방호복 좀비 · (드물게) 토르크(infected_pig)
 *   6~8  전부 + 상위 비중 증가
 * 자연 스폰이 아닌 '불려온 떼'이므로 egg 전용 신규 몹도 여기서는 등장한다.
 */
public final class HordeCompose {
    private HordeCompose() {}

    private record W(EntityType<? extends Mob> type, int weight) {}

    private static List<W> table(int stage) {
        List<W> t = new ArrayList<>();
        // 공통(0~)
        t.add(new W(ModEntities.INFECTED_HUMAN.get(), 40));
        t.add(new W(ModEntities.INFECTED_COW.get(), 8));
        t.add(new W(ModEntities.INFECTED_SHEEP.get(), 8));
        t.add(new W(ModEntities.INFECTED_HOG.get(), 8));
        t.add(new W(ModEntities.INFECTED_WOLF.get(), 14));
        if (stage >= 2) {
            t.add(new W(ModEntities.INFECTED_VILLAGER.get(), 22));
            t.add(new W(ModEntities.INFECTED_SPIDER.get(), 12));
            t.add(new W(ModEntities.INFECTED_HORSE.get(), 7));
        }
        if (stage >= 4) {
            t.add(new W(ModEntities.SOLDIER_ZOMBIE.get(), stage >= 6 ? 26 : 16));
            t.add(new W(ModEntities.HAZMAT_ZOMBIE.get(), stage >= 6 ? 20 : 12));
            t.add(new W(ModEntities.INFECTED_PIG.get(), stage >= 6 ? 6 : 3));   // 토르크 트리아스(드묾)
        }
        return t;
    }

    /** count 마리 구성을 뽑아 반환. */
    public static List<EntityType<? extends Mob>> rollWave(int stage, RandomSource rnd, int count) {
        List<W> t = table(stage);
        int total = 0; for (W w : t) total += w.weight();
        List<EntityType<? extends Mob>> out = new ArrayList<>(count);
        for (int n = 0; n < count; n++) {
            int pick = rnd.nextInt(total), acc = 0;
            for (W w : t) { acc += w.weight(); if (pick < acc) { out.add(w.type()); break; } }
        }
        return out;
    }
}
