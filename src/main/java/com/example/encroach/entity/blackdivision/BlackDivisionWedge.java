package com.example.encroach.entity.blackdivision;

import com.encroach.tacgear.client.mob.BdPiece;
import com.example.encroach.client.model.BlackDivisionWedgeModel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.Set;

/** 블랙 디비전 보스 웨지 — 체력 750(원문 부위 합). 장비 전부 + 전용 점퍼 · 장갑. */
public class BlackDivisionWedge extends BlackDivisionNpc implements BlackDivisionWedgeModel.Animated {
    public BlackDivisionWedge(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 750.0).add(Attributes.MOVEMENT_SPEED, 0.30).add(Attributes.FOLLOW_RANGE, 64.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.6).add(Attributes.ATTACK_DAMAGE, 8.0);   // 토마호크
    }

    @Override protected String voiceSpeaker() { return "wedge"; }
    @Override protected Set<BdPiece> fullGear() { return EnumSet.allOf(BdPiece.class); }
}
