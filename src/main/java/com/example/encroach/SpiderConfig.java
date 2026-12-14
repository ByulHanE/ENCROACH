package com.example.encroach;

import net.neoforged.neoforge.common.ModConfigSpec;

/**
 * config/encroach-spider.toml — 조로구모(infected_spider): 안에서부터 터진 거미. 둥지에 거미줄 덫을 치고, 시체를 고치로 감싸 감염체로 깨움.
 * 시간은 틱(20틱 = 1초). 판정 자리(앞 · 위 · 옆, 블록)는 모델 애니메이션에서 잰 값(조로구모_검수.md).
 */
public final class SpiderConfig {
    private SpiderConfig() {}
    private static final ModConfigSpec.Builder B = new ModConfigSpec.Builder();
    private static ModConfigSpec.DoubleValue d(String k, String c, double v, double lo, double hi) { return B.comment(c).defineInRange(k, v, lo, hi); }
    private static ModConfigSpec.IntValue i(String k, String c, int v, int lo, int hi) { return B.comment(c).defineInRange(k, v, lo, hi); }

    static { B.comment("기본 능력치").push("stats"); }
    public static final ModConfigSpec.DoubleValue HEALTH = d("health", "체력", 34, 1, 10000);
    public static final ModConfigSpec.DoubleValue ARMOR = d("armor", "방어", 3, 0, 30);
    public static final ModConfigSpec.DoubleValue SPEED = d("speed", "걷기 속도 (추격은 ×1.2)", 0.28, 0.01, 2);
    public static final ModConfigSpec.DoubleValue KNOCKBACK = d("knockbackResistance", "넉백 저항", 0.3, 0, 1);
    public static final ModConfigSpec.DoubleValue HUNT = d("nightHuntRadius", "밤에 둥지 밖으로 사냥 나가는 거리 / 대상 찾는 거리", 16, 4, 64);
    public static final ModConfigSpec.DoubleValue WEAK_MOUTH = d("weakpointMouthMultiplier", "입이 4갈래로 벌어져 있을 때(물기 예비 동작) 정면에서 맞으면 피해 배율", 2.0, 1, 10);
    public static final ModConfigSpec.DoubleValue WEAK_BACK = d("weakpointBackMultiplier", "위에서(등 틈 속살) 맞으면 피해 배율", 1.5, 1, 10);
    public static final ModConfigSpec.DoubleValue RETREAT = d("retreatHealthRatio", "체력이 이 비율 아래면 둥지로 물러나 고치를 지킴", 0.3, 0, 1);
    public static final ModConfigSpec.IntValue SPAWN_PHASE = i("spawnPhase", "잠식 몇 단계부터 자연 스폰", 2, 0, 10);
    static { B.pop(); }

    static { B.comment("① 4갈래 입 물기 (판정 12틱, 앞 1.3 · 높이 0.35, 반경 0.8)").push("bite"); }
    public static final ModConfigSpec.DoubleValue BITE_DMG = d("damage", "피해", 6, 0, 1000);
    public static final ModConfigSpec.IntValue BITE_INFECT = i("infectStacks", "균사 침투 단계 + (감염 수치 '중')", 1, 0, 5);
    public static final ModConfigSpec.DoubleValue BITE_INFECT_EXTRA = d("infectExtraChance", "한 단계 더 올릴 확률", 0.4, 0, 1);
    public static final ModConfigSpec.DoubleValue BITE_RANGE = d("range", "이 거리 안에서 사용", 1.8, 0.5, 5);
    public static final ModConfigSpec.IntValue BITE_CD = i("cooldown", "재사용(틱)", 30, 0, 1200);
    static { B.pop(); }

    static { B.comment("② 앞다리 찍기 (판정 10틱, 앞 2.12 · 좌우 ±0.48 두 곳, 반경 0.6)").push("stab"); }
    public static final ModConfigSpec.DoubleValue STAB_DMG = d("damage", "한 곳당 피해", 4, 0, 1000);
    public static final ModConfigSpec.IntValue STAB_SLOW = i("slowTicks", "둔화(틱)", 10, 0, 600);
    public static final ModConfigSpec.DoubleValue STAB_RANGE = d("range", "이 거리 안에서 사용", 2.5, 0.5, 6);
    public static final ModConfigSpec.IntValue STAB_CD = i("cooldown", "재사용(틱)", 60, 0, 1200);
    static { B.pop(); }

    static { B.comment("③ 거미줄 쏘기 (발사 14틱, 배 끝에서)").push("web"); }
    public static final ModConfigSpec.DoubleValue WEB_MIN = d("minRange", "이 거리 밖에서", 5, 0, 30);
    public static final ModConfigSpec.DoubleValue WEB_MAX = d("maxRange", "이 거리 안에서", 10, 1, 40);
    public static final ModConfigSpec.DoubleValue WEB_SPEED = d("speed", "투사체 속도", 1.4, 0.1, 5);
    public static final ModConfigSpec.IntValue WEB_ROOT = i("rootTicks", "묶임(이동 불가) 시간(틱)", 40, 0, 600);
    public static final ModConfigSpec.IntValue WEB_CD = i("cooldown", "재사용(틱)", 160, 0, 2400);
    static { B.pop(); }

    static { B.comment("④ 끌어올리기 (벽 · 천장 위에서 아래 대상을 실로 붙잡음, 판정 12틱)").push("hoist"); }
    public static final ModConfigSpec.DoubleValue HOIST_DOWN = d("maxDrop", "아래로 이 높이 안의 대상", 6, 1, 20);
    public static final ModConfigSpec.DoubleValue HOIST_SIDE = d("maxSide", "옆으로 이 거리 안", 2.5, 0.5, 10);
    public static final ModConfigSpec.DoubleValue HOIST_LIFT = d("lift", "끌어올리는 높이(칸)", 2, 0, 10);
    public static final ModConfigSpec.IntValue HOIST_HOLD = i("holdTicks", "매다는 시간(틱)", 60, 0, 1200);
    public static final ModConfigSpec.DoubleValue HOIST_DMG = d("damagePerSecond", "매달린 동안 초당 피해", 1, 0, 100);
    public static final ModConfigSpec.IntValue HOIST_CD = i("cooldown", "재사용(틱)", 300, 0, 6000);
    static { B.pop(); }

    static { B.comment("둥지 · 거미줄 덫 · 고치").push("nest"); }
    public static final ModConfigSpec.IntValue TRAP_MAX = i("webTrapMax", "둥지 주변 거미줄 덫 최대 수", 8, 0, 64);
    public static final ModConfigSpec.IntValue TRAP_EVERY = i("webTrapEveryTicks", "덫 하나 치는 간격(틱)", 400, 20, 24000);
    public static final ModConfigSpec.IntValue TRAP_RADIUS = i("nestRadius", "둥지 반경(칸)", 8, 2, 32);
    public static final ModConfigSpec.IntValue TRAP_ROOT = i("trapRootTicks", "덫을 밟으면 묶임(틱)", 40, 0, 600);
    public static final ModConfigSpec.IntValue COCOON_SECONDS = i("cocoonHatchSeconds", "시체를 감싸기 시작해 감염체로 깨어날 때까지(초)", 60, 7, 600);
    public static final ModConfigSpec.DoubleValue COCOON_SEARCH = d("cocoonSearch", "고치로 감쌀 시체를 찾는 거리", 12, 2, 48);
    static { B.pop(); }

    public static final ModConfigSpec SPEC = B.build();
}
