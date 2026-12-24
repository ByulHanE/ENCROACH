package com.example.encroach.client.impact;

import com.tacz.guns.entity.EntityKineticBullet;
import net.minecraft.world.entity.Entity;

/** TaCZ 클래스를 직접 쓰는 곳은 여기 한 곳뿐. TaCZ 가 없으면 이 클래스는 불리지 않습니다. */
final class WaterSplashBullet {
    private WaterSplashBullet() {}

    /** TaCZ 총알(기본 총 · 총기 팩 · 같은 총알을 쓰는 애드온 총 모두) */
    static boolean is(Entity e) {
        return e instanceof EntityKineticBullet;
    }
}
