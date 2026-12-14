package com.example.encroach.entity.infected;

import com.example.encroach.entity.ModEntities;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/**
 * 갈라진 머리 기생체: 갈라진 감염체가 죽을 때 떨어져 나온 머리가 촉수 다리로 기어 다님.
 * 일반 머리 기생체처럼 사람을 피하며 주민을 찾아 파고들지만, 그 숙주는 '갈라진 감염체'가 됨.
 * 일반 머리 기생체보다 조금 더 단단하고 빠름.
 */
public class SplitHeadEntity extends HeadCrawlerEntity {
    public SplitHeadEntity(EntityType<? extends Monster> type, Level level) {
        super(type, level);
    }

    public static AttributeSupplier.Builder createAttributes() {
        return HeadCrawlerEntity.createAttributes()
                .add(Attributes.MAX_HEALTH, 12.0)
                .add(Attributes.MOVEMENT_SPEED, 0.37)
                .add(Attributes.ARMOR, 2.0);
    }

    /** 2단계: 더 빠르고 단단해 도망보다 숙주 돌진 우선 — 숙주가 8칸 안이면 위협이 있어도 돌진 */
    @Override protected double chargeRange() { return com.example.encroach.AiConfig.HC_SPLIT_CHARGE.get(); }

    @Override
    protected EntityType<? extends Mob> hostInto() {
        return ModEntities.SPLITFACE.get();
    }
}
