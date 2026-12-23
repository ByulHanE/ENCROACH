package com.example.encroach.entity.blackdivision;

import com.encroach.tacgear.client.mob.BdPiece;
import com.example.encroach.client.model.BlackDivisionGuardModel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;

import java.util.EnumSet;
import java.util.Set;

/** 블랙 디비전 경호원(3~6명) — 체력 750(사용자 확인 대기). 점퍼 없음. 음성 연결표가 생기기 전까지 말하지 않음. */
public class BlackDivisionGuard extends BlackDivisionNpc implements BlackDivisionGuardModel.Animated {
    public BlackDivisionGuard(EntityType<? extends PathfinderMob> type, Level level) { super(type, level); }

    public static AttributeSupplier.Builder createAttributes() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 750.0).add(Attributes.MOVEMENT_SPEED, 0.30).add(Attributes.FOLLOW_RANGE, 48.0)
                .add(Attributes.KNOCKBACK_RESISTANCE, 0.4).add(Attributes.ATTACK_DAMAGE, 8.0);   // 토마호크
    }

    @Override protected String voiceSpeaker() { return "guard"; }
    @Override protected Set<BdPiece> fullGear() { return EnumSet.complementOf(EnumSet.of(BdPiece.JACKET)); }
}
