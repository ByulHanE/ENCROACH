package com.example.encroach.core;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * "이 생물이 감염된 채 죽으면 무엇으로 되살아나는가" 표.
 * 3단계(숙주체)를 만들 때 여기에 채운다. 표에 없는 생물은 되살아나지 않는다.
 */
public final class Reanimation {
    private static final Map<EntityType<?>, Supplier<? extends EntityType<? extends Mob>>> TABLE = new HashMap<>();

    public static void register(EntityType<?> from, Supplier<? extends EntityType<? extends Mob>> to) {
        TABLE.put(from, to);
    }

    public static EntityType<? extends Mob> target(EntityType<?> from) {
        Supplier<? extends EntityType<? extends Mob>> s = TABLE.get(from);
        return s == null ? null : s.get();
    }

    private Reanimation() {}
}
