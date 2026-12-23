package com.example.encroach.client.gun;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.decoration.ArmorStand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;

/**
 * 카타나 거합 판정 = 지나온 길 전체 (2026-12-20 사용자: "길 전체").
 * LR 은 근접 대상을 클라이언트가 골라 서버로 보냄 → 거합을 시작한 자리를 기억해 두고,
 * 피해 순간(LR collectTargets, mixin) 에 시작 → 지금 자리 사이 길 둘레 {@link #RADIUS} 블록 안의 생물을 대상으로 바꿈.
 * 서버는 LR 대로 "플레이어와의 거리 ≤ max_range(6)" 만 봄.
 */
public final class KatanaIai {
    static final double RADIUS = 1.5;      // 길 둘레 (블록)
    static final int KEEP_TICKS = 40;      // 시작 자리를 기억하는 시간 (피해는 18틱 뒤)
    private static Vec3 start;
    private static int startTick = -1000;

    private KatanaIai() {}

    /** 로컬 플레이어가 칼집 자세에서 거합을 시작할 때 ({@link KatanaAnim#onAttack}) */
    static void begin(LivingEntity e) {
        Minecraft mc = Minecraft.getInstance();
        if (e != mc.player) return;
        start = e.position();
        startTick = e.tickCount;
    }

    /** @return 길 대상 (null 이면 LR 판정 그대로) */
    public static List<Entity> targets(Player p) {
        if (start == null || p != Minecraft.getInstance().player) return null;
        if (p.tickCount - startTick > KEEP_TICKS || p.tickCount < startTick) { start = null; return null; }
        if (!KatanaAnim.ID.equals(MeleeAnim.weaponId(p.getMainHandItem()))) return null;
        double mid = p.getBbHeight() * 0.5;
        Vec3 a = start.add(0, mid, 0), b = p.position().add(0, mid, 0);
        start = null;
        AABB box = new AABB(a, b).inflate(RADIUS + 2.0);
        List<Entity> out = new ArrayList<>();
        for (Entity t : p.level().getEntities(p, box)) {
            if (!(t instanceof LivingEntity le) || !le.isAlive() || le.isSpectator()) continue;
            if (t instanceof ArmorStand as && as.isMarker()) continue;
            AABB tb = t.getBoundingBox().inflate(RADIUS);
            if (tb.contains(a) || tb.contains(b) || tb.clip(a, b).isPresent()) out.add(t);
        }
        out.sort((x, y) -> Double.compare(x.distanceToSqr(p), y.distanceToSqr(p)));   // 가까운 순 (LR 한 번에 보낼 수 제한 대비)
        return out;
    }
}
