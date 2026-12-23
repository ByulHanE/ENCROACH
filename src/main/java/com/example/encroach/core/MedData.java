package com.example.encroach.core;

import com.example.encroach.ContaminationConfig;
import com.example.encroach.EncroachConfig;
import com.example.encroach.network.MedPayloads;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * 의료 단말기에 보낼 진단 정보 (서버만 아는 것). 체력·허기·걸린 효과는 클라이언트가 직접 앎.
 *  - 식중독: 먹은 뒤 지난 시간, 지금 단계, 해독 주사 면역 남은 시간, 4단계 감염 판정
 *  - 설정값: 식중독 단계 시각, 구급약이 고치는 단계, 해독제가 낮추는 단계, 균사 침투 최대 단계, 감염 확률 (설명 문구에 그대로 넣음)
 */
public final class MedData {
    private MedData() {}

    /** fresh = 방금 데이터칩을 읽은 의료 분야 (Skill 순번 비트) → 화면이 인식·업데이트 연출 */
    public static void send(ServerPlayer p, boolean open, int fresh) {
        CompoundTag t = build(p);
        t.putInt("Fresh", fresh);
        PacketDistributor.sendToPlayer(p, new MedPayloads.Data(open, t));
    }

    private static CompoundTag build(ServerPlayer p) {
        CompoundTag t = new CompoundTag();
        Contamination.Poison s = Contamination.poison(p);
        t.putInt("PoisonT", s.t()); t.putInt("PoisonStage", s.t() < 0 ? 0 : Contamination.stageOf(s.t()));
        t.putInt("Immune", s.immune()); t.putBoolean("FoodInfected", s.infected());
        t.putInt("S2", ContaminationConfig.STAGE2_AT.get()); t.putInt("S3", ContaminationConfig.STAGE3_AT.get()); t.putInt("S4", ContaminationConfig.STAGE4_AT.get());
        t.putInt("FirstAidMax", com.example.encroach.skill.Skills.firstAidMax(p, ContaminationConfig.FIRST_AID_MAX_STAGE.get()));
        t.putInt("DetoxImmune", ContaminationConfig.DETOX_IMMUNE_TICKS.get());
        t.putInt("AntidoteLv", EncroachConfig.ANTIDOTE_LEVELS.get());
        t.putInt("InfMax", EncroachConfig.INFECTION_MAX_LEVEL.get());
        t.putInt("InfChance", (int) Math.round(EncroachConfig.INFECTION_CHANCE_PLAYER.get() * 100));
        t.putInt("InfTicks", EncroachConfig.INFECTION_HIT_TICKS.get());
        t.putInt("FoodChance", (int) Math.round(ContaminationConfig.HIT_CHANCE.get() * 100));
        return t;
    }
}
