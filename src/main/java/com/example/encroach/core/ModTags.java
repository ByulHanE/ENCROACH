package com.example.encroach.core;

import com.example.encroach.EncroachMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

/** 데이터팩 태그. data/encroach/tags/entity_type/*.json 에서 몹을 넣고 뺄 수 있다. */
public final class ModTags {
    /** 이 모드의 감염체. 이 몹이 생물을 죽이면 잠식도가 오르고, 맞은 생물에게 균사 침투가 붙는다. */
    public static final TagKey<EntityType<?>> INFECTED = TagKey.create(Registries.ENTITY_TYPE, EncroachMod.id("infected"));
    /** 총소리를 듣고 몰려오는 몹. 기본값: 감염체 전부 + 바닐라 좀비 종류(테스트용). */
    public static final TagKey<EntityType<?>> HEARS_GUNFIRE = TagKey.create(Registries.ENTITY_TYPE, EncroachMod.id("hears_gunfire"));

    /** 감염체 탐지(측정기 레이더·개수)에 절대 잡히지 않는 몹. 기본값: 나흐체러 */
    public static final TagKey<EntityType<?>> DETECTOR_IMMUNE = TagKey.create(Registries.ENTITY_TYPE, EncroachMod.id("detector_immune"));
    /** 군체의 어머니가 자기 새끼로 여기는 몹 (해치면 보복·분노, 위험하면 감싸 줌) */
    public static final TagKey<EntityType<?>> COLONY_BROOD = TagKey.create(Registries.ENTITY_TYPE, EncroachMod.id("colony_brood"));

    private ModTags() {}
}
